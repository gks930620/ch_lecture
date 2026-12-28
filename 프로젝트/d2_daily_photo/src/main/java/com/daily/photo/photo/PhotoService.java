package com.daily.photo.photo;

import com.daily.photo.common.dto.PageResponse;
import com.daily.photo.common.exception.BusinessException;
import com.daily.photo.common.file.FileStore;
import com.daily.photo.comment.repository.CommentRepository;
import com.daily.photo.jwt.entity.UserEntity;
import com.daily.photo.jwt.repository.UserRepository;
import com.daily.photo.photo.dto.LikeResultDTO;
import com.daily.photo.photo.dto.PhotoDTO;
import com.daily.photo.photo.repository.PhotoLikeRepository;
import com.daily.photo.photo.repository.PhotoRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PhotoService {

    public static final int FEED_PAGE_SIZE = 10;  // 스펙 고정: 페이지당 10개

    private final PhotoRepository photoRepository;
    private final PhotoLikeRepository photoLikeRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final FileStore fileStore;

    /**
     * 피드 목록 (최신순, 페이지당 10개 — 무한 스크롤용).
     *
     * [연관 데이터 조회 설계 — 페이지 크기와 상관없이 쿼리 4번 고정]
     * 사진 카드마다 좋아요 수·내 좋아요 여부·댓글 수를 그때그때 조회하면
     * 사진 10개 × 3종류 = 30번의 쿼리가 추가로 나간다. 이것이 N+1 문제다.
     * 여기서는 "먼저 사진 10개를 가져오고 → 그 id 묶음으로 집계를 IN 쿼리 한 방씩" 조회한다.
     *   ① 사진 10개 + 작성자 (join fetch)     — 쿼리 1
     *   ② 10개의 좋아요 수 (IN + GROUP BY)     — 쿼리 2
     *   ③ 10개 중 내가 누른 사진 id들 (IN)     — 쿼리 3
     *   ④ 10개의 댓글 수 (IN + GROUP BY)       — 쿼리 4
     * 콘솔의 SQL 로그로 실제 쿼리 횟수를 직접 세어 보자.
     */
    public PageResponse<PhotoDTO> getFeed(int page, Long myUserId) {
        // ① 사진 페이지 조회 (작성자 join fetch — 최신순은 JPQL의 order by가 담당)
        Slice<PhotoEntity> slice = photoRepository.findFeed(PageRequest.of(page, FEED_PAGE_SIZE));
        List<PhotoEntity> photos = slice.getContent();

        if (photos.isEmpty()) {
            return PageResponse.of(slice, List.of());
        }

        List<Long> photoIds = photos.stream().map(PhotoEntity::getId).toList();

        // ② 좋아요 수: (photoId → count) Map으로 변환
        Map<Long, Long> likeCounts = toCountMap(photoLikeRepository.countByPhotoIds(photoIds));

        // ③ 내가 좋아요 누른 사진 id 집합
        Set<Long> myLikedIds = new HashSet<>(photoLikeRepository.findLikedPhotoIds(myUserId, photoIds));

        // ④ 댓글 수
        Map<Long, Long> commentCounts = toCountMap(commentRepository.countByPhotoIds(photoIds));

        // 조회해 둔 Map/Set에서 꺼내 DTO 조립 — 여기서는 쿼리가 안 나간다.
        List<PhotoDTO> content = photos.stream()
            .map(photo -> PhotoDTO.from(photo,
                likeCounts.getOrDefault(photo.getId(), 0L),
                myLikedIds.contains(photo.getId()),
                commentCounts.getOrDefault(photo.getId(), 0L),
                myUserId))
            .toList();

        return PageResponse.of(slice, content);
    }

    /**
     * 사진 업로드 — 하루 1장 규칙.
     * "오늘"의 기준: 서버 시각으로 오늘 0시 ~ 내일 0시.
     */
    @Transactional
    public PhotoDTO upload(Long myUserId, MultipartFile image, String caption) {
        if (image == null || image.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "사진을 선택해주세요.");
        }
        if (image.getContentType() == null || !image.getContentType().startsWith("image/")) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "이미지 파일만 올릴 수 있어요.");
        }
        if (caption == null || caption.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "한 줄 문구를 입력해주세요.");
        }
        if (caption.length() > 100) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "문구는 100자 이내로 입력해주세요.");
        }

        // 하루 1장 규칙: 오늘 이미 올렸으면 400 + 고정 메시지 (스펙 그대로)
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime tomorrowStart = todayStart.plusDays(1);
        boolean alreadyUploadedToday = photoRepository
            .existsByWriterIdAndCreatedDateGreaterThanEqualAndCreatedDateLessThan(
                myUserId, todayStart, tomorrowStart);
        if (alreadyUploadedToday) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "DAILY_LIMIT", "내일 다시 올릴 수 있어요");
        }

        // 파일을 uploads/ 폴더에 저장하고, DB에는 웹 경로만 저장
        String imagePath = fileStore.saveImage(image);

        UserEntity writer = userRepository.findById(myUserId)
            .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "회원 정보를 찾을 수 없습니다."));

        PhotoEntity photo = new PhotoEntity();
        photo.setWriter(writer);
        photo.setCaption(caption.trim());
        photo.setImagePath(imagePath);
        photoRepository.save(photo);

        return PhotoDTO.from(photo, 0, false, 0, myUserId);
    }

    /**
     * 좋아요 토글 — 1인 1회.
     * 이미 눌렀으면 취소(DELETE), 안 눌렀으면 등록(INSERT).
     * 여러 번 눌러도 "등록↔취소"가 번갈아 될 뿐 한 사람의 좋아요가 2개 이상 쌓이지 않는다.
     * ※ 토글은 멱등이 아니다 — 같은 요청을 두 번 보내면 결과가 원래대로 돌아간다.
     *   멱등하게 만들려면 "좋아요 등록(PUT)"과 "좋아요 취소(DELETE)"로 API를 나눈다.
     * 만약의 동시 요청으로 인한 중복 INSERT는 (user_id, photo_id) 유니크 제약이 최종적으로 막는다.
     */
    @Transactional
    public LikeResultDTO toggleLike(Long myUserId, Long photoId) {
        PhotoEntity photo = photoRepository.findById(photoId)
            .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "PHOTO_NOT_FOUND", "존재하지 않는 사진입니다."));

        boolean liked = photoLikeRepository.findByUserIdAndPhotoId(myUserId, photoId)
            .map(existing -> {           // 이미 눌렀음 → 취소
                photoLikeRepository.delete(existing);
                return false;
            })
            .orElseGet(() -> {           // 안 눌렀음 → 등록
                UserEntity me = userRepository.findById(myUserId)
                    .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "회원 정보를 찾을 수 없습니다."));
                PhotoLikeEntity like = new PhotoLikeEntity();
                like.setUser(me);
                like.setPhoto(photo);
                photoLikeRepository.save(like);
                return true;
            });

        return new LikeResultDTO(liked, photoLikeRepository.countByPhotoId(photoId));
    }

    /**
     * 내 프로필 — 내가 올린 사진 모아보기.
     * 피드와 같은 이유로 좋아요/댓글 수를 IN 쿼리로 한꺼번에 조회한다.
     */
    public List<PhotoDTO> getMyPhotos(Long myUserId) {
        List<PhotoEntity> photos = photoRepository.findMyPhotos(myUserId);
        if (photos.isEmpty()) {
            return List.of();
        }

        List<Long> photoIds = photos.stream().map(PhotoEntity::getId).toList();
        Map<Long, Long> likeCounts = toCountMap(photoLikeRepository.countByPhotoIds(photoIds));
        Set<Long> myLikedIds = new HashSet<>(photoLikeRepository.findLikedPhotoIds(myUserId, photoIds));
        Map<Long, Long> commentCounts = toCountMap(commentRepository.countByPhotoIds(photoIds));

        return photos.stream()
            .map(photo -> PhotoDTO.from(photo,
                likeCounts.getOrDefault(photo.getId(), 0L),
                myLikedIds.contains(photo.getId()),
                commentCounts.getOrDefault(photo.getId(), 0L),
                myUserId))
            .toList();
    }

    // [photoId, count] 목록 → Map<photoId, count> 변환 공통 처리
    private Map<Long, Long> toCountMap(List<Object[]> rows) {
        return rows.stream()
            .collect(Collectors.toMap(row -> (Long) row[0], row -> (Long) row[1]));
    }
}
