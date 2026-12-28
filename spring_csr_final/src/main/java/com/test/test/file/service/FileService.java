package com.test.test.file.service;

import com.test.test.common.exception.AccessDeniedException;
import com.test.test.common.exception.EntityNotFoundException;
import com.test.test.community.repository.CommunityRepository;
import com.test.test.file.dto.FileDetailDTO;
import com.test.test.file.entity.FileEntity;
import com.test.test.file.repository.FileRepository;
import com.test.test.file.strategy.FileStorageStrategy.FileUploadResult;
import com.test.test.file.util.UploadFilePolicy;
import com.test.test.jwt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class FileService {

    // 에디터 이미지는 글이 저장되기 전에 올라오므로, 아직 연결할 글이 없다는 뜻으로 refId=0을 쓴다
    private static final Long NOT_LINKED_REF_ID = 0L;

    private final FileRepository fileRepository;
    private final CommunityRepository communityRepository;
    private final UserRepository userRepository;

    /**
     * 업로드해도 되는지 확인 (물리 파일을 저장하기 전에 호출)
     * 1. 허용된 파일 형식인가 → 아니면 400
     * 2. 파일을 붙이려는 대상(글/프로필)의 주인인가 → 아니면 403
     */
    public void validateUpload(List<MultipartFile> files, Long refId, FileEntity.RefType refType,
                               FileEntity.Usage usage, String username) {
        UploadFilePolicy.validate(files, usage);

        if (NOT_LINKED_REF_ID.equals(refId)) {
            return;
        }
        if (!isRefOwner(refId, refType, username)) {
            throw AccessDeniedException.forUpdate(refType.name());
        }
    }

    /**
     * 파일 경로 조회 (통합 검색 - QueryDSL 동적 쿼리)
     * @param refId 참조 ID
     * @param refType COMMUNITY, USER
     * @param usage THUMBNAIL, IMAGES, ATTACHMENT (선택, null 가능)
     * @return 파일 웹 경로 리스트 (Supabase: CDN URL, 로컬: /uploads/xxx)
     */
    public List<String> getFilePaths(Long refId, FileEntity.RefType refType, FileEntity.Usage usage) {
        // QueryDSL 동적 쿼리 실행
        List<FileEntity> files = fileRepository.searchFiles(refId, refType, usage);

        // DB에 저장된 filePath 그대로 반환 (CDN URL 또는 /uploads/xxx)
        return files.stream()
                .map(FileEntity::getFilePath)
                .toList();
    }

    /**
     * 파일 정보 DB 저장 (물리적 저장은 FileUtil에서 처리)
     * @param uploadResults FileUtil에서 저장한 파일 결과 리스트
     * @param refId 참조 ID
     * @param refType 참조 타입
     * @param usage 파일 용도
     * @param uploaderUsername 업로드한 사용자 (삭제 권한 확인용)
     * @return 저장된 파일 웹 경로 리스트 (Supabase: CDN URL, 로컬: /uploads/xxx)
     */
    @Transactional
    public List<String> saveFiles(List<FileUploadResult> uploadResults, Long refId,
                                   FileEntity.RefType refType, FileEntity.Usage usage,
                                   String uploaderUsername) {
        return uploadResults.stream()
                .map(result -> {
                    FileEntity fileEntity = FileEntity.builder()
                            .originalFileName(result.getOriginalFilename())
                            .storedFileName(result.getStoredFilename())
                            .filePath(result.getWebPath())  // 웹 경로 저장 (CDN URL 또는 /uploads/xxx)
                            .fileSize(result.getFileSize())
                            .contentType(result.getContentType())
                            .refId(refId)
                            .refType(refType)
                            .fileUsage(usage)
                            .uploaderUsername(uploaderUsername)
                            .build();

                    fileRepository.save(fileEntity);

                    log.info("파일 정보 DB 저장 완료 - refId: {}, refType: {}, 파일명: {}, 경로: {}",
                            refId, refType, result.getStoredFilename(), result.getWebPath());

                    return result.getWebPath();  // CDN URL 또는 /uploads/xxx 반환
                })
                .toList();
    }

    /**
     * 에디터 이미지 연결 (글 등록/수정 시 호출)
     *
     * 에디터 이미지는 글이 저장되기 전에 refId=0으로 올라온다. 글이 저장되면 본문에 실제로 남아 있는 이미지를 글에 연결하고,
     * 본문에서 빠진 이미지는 연결을 푼다. 그래야 "refId=0 = 어디에도 쓰이지 않는 파일"이 되어 나중에 안심하고 정리할 수 있다.
     */
    @Transactional
    public void syncEditorImages(Long communityId, String content, String username) {
        fileRepository.findByRefIdAndRefTypeAndFileUsageAndUploaderUsername(
                        NOT_LINKED_REF_ID, FileEntity.RefType.COMMUNITY, FileEntity.Usage.IMAGES, username).stream()
                .filter(file -> content.contains(file.getFilePath()))
                .forEach(file -> file.linkTo(communityId));

        fileRepository.searchFiles(communityId, FileEntity.RefType.COMMUNITY, FileEntity.Usage.IMAGES).stream()
                .filter(file -> !content.contains(file.getFilePath()))
                .forEach(file -> file.linkTo(NOT_LINKED_REF_ID));
    }

    /**
     * 파일 ID로 파일 정보 조회 (다운로드용)
     * @param fileId 파일 ID
     * @return 파일 엔티티
     */
    public FileEntity getFileById(Long fileId) {
        return fileRepository.findById(fileId).orElse(null);
    }

    /**
     * 파일 삭제 (DB에서만 삭제, 물리 파일은 배치로 처리)
     * 로그인 여부(인증)만으로는 부족하다. "이 파일을 지워도 되는 사람인가"(인가)까지 확인한다.
     * @param fileId 삭제할 파일 ID
     * @param username 요청한 사용자 — 업로드한 본인 또는 파일이 붙은 글의 작성자만 삭제 가능
     */
    @Transactional
    public void deleteFile(Long fileId, String username) {
        FileEntity fileEntity = fileRepository.findById(fileId)
                .orElseThrow(() -> EntityNotFoundException.of("File", fileId));

        if (!username.equals(fileEntity.getUploaderUsername()) && !isLinkedRefOwner(fileEntity, username)) {
            throw AccessDeniedException.forDelete("File");
        }

        fileRepository.delete(fileEntity);
        log.info("파일 삭제 완료 - fileId: {}, 파일명: {}", fileId, fileEntity.getOriginalFileName());
    }

    /**
     * 파일 상세 정보 조회 (원본 파일명 포함)
     * @param refId 참조 ID
     * @param refType COMMUNITY, USER
     * @param usage THUMBNAIL, IMAGES, ATTACHMENT (선택, null 가능)
     * @return 파일 상세 정보 리스트
     */
    public List<FileDetailDTO> getFileDetails(Long refId, FileEntity.RefType refType, FileEntity.Usage usage) {
        List<FileEntity> files = fileRepository.searchFiles(refId, refType, usage);

        return files.stream()
                .map(FileDetailDTO::from)
                .toList();
    }

    /** 파일이 붙어 있는 글(프로필)의 주인인가. 아직 연결되지 않았거나 원본이 삭제됐으면 false */
    private boolean isLinkedRefOwner(FileEntity file, String username) {
        if (file.getRefId() == null || NOT_LINKED_REF_ID.equals(file.getRefId()) || file.getRefType() == null) {
            return false;
        }
        try {
            return isRefOwner(file.getRefId(), file.getRefType(), username);
        } catch (EntityNotFoundException e) {
            return false;
        }
    }

    private boolean isRefOwner(Long refId, FileEntity.RefType refType, String username) {
        return switch (refType) {
            case COMMUNITY -> communityRepository.findByIdAndIsDeletedFalse(refId)
                    .orElseThrow(() -> EntityNotFoundException.of("Community", refId))
                    .isWrittenBy(username);
            case USER -> userRepository.findByUsername(username)
                    .map(user -> user.getId().equals(refId))
                    .orElse(false);
        };
    }
}
