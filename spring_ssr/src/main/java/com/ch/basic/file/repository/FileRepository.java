package com.ch.basic.file.repository;

import com.ch.basic.file.entity.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 파일 Repository — JPA 기본 CRUD + QueryDSL 커스텀 쿼리
 *
 * JpaRepository: save, findById, delete 등 기본 CRUD
 * FileRepositoryCustom: QueryDSL 동적 검색 (searchFiles)
 */
public interface FileRepository extends JpaRepository<FileEntity, Long>, FileRepositoryCustom {

    /**
     * Spring Data JPA 쿼리 메서드: IN 쿼리로 여러 refId의 파일을 한번에 조회
     * findBy + RefIdIn + And + RefType
     * → SELECT * FROM files WHERE ref_id IN (?, ?, ?) AND ref_type = ?
     */
    List<FileEntity> findByRefIdInAndRefType(List<Long> refIds, FileEntity.RefType refType);

    /**
     * 고아 파일 조회: refId가 0이고, 마지막 수정일이 특정 시간 이전인 파일들
     */
    List<FileEntity> findByRefIdAndUpdatedAtBefore(Long refId, LocalDateTime updatedAt);

    /**
     * 에디터 이미지 연결: 업로드 때 refId=0으로 저장된 이미지들을 글 ID에 연결한다.
     *
     * ※ ids는 클라이언트가 보낸 값이라 남의 파일 번호가 섞여 있을 수 있다.
     *    그래서 "내가 올렸고(uploaderId) + 아직 어느 글에도 연결되지 않은(refId=0)" 이미지만 바뀌도록
     *    조건을 WHERE에 넣는다. 조건이 없으면 남의 글 이미지를 가져와 지워버릴 수 있다.
     */
    @Modifying
    @Query("update FileEntity f set f.refId = :refId, f.updatedAt = CURRENT_TIMESTAMP "
            + "where f.id in :ids and f.refId = 0 and f.uploaderId = :uploaderId "
            + "and f.fileUsage = com.ch.basic.file.entity.FileEntity.Usage.IMAGES")
    int linkEditorImages(@Param("refId") Long refId, @Param("ids") List<Long> ids, @Param("uploaderId") Long uploaderId);

    /**
     * 안전한 파일 삭제(고아 처리):
     * 주어진 file id들이 실제로 해당 refId(게시글)에 속해 있을 때만 refId를 0으로 변경
     * (다른 게시글의 파일을 삭제하지 못하도록 방어)
     *
     * ※ updatedAt도 함께 갱신한다. JPQL 벌크 update는 @PreUpdate 콜백을 거치지 않으므로
     *    직접 set하지 않으면 updatedAt이 그대로 남는다. 고아 정리 스케줄러가
     *    "updatedAt < 24시간 전" 기준으로 삭제하므로, 고아가 된 시점부터 유예를 세려면 필요.
     */
    @Modifying
    @Query("update FileEntity f set f.refId = 0, f.updatedAt = CURRENT_TIMESTAMP where f.id in :ids and f.refId = :currentRefId")
    int detachFiles(@Param("ids") List<Long> ids, @Param("currentRefId") Long currentRefId);

    /**
     * 삭제된 게시글에 속한 파일들을 고아 처리 (refId=0으로 변경) (스케줄러용)
     * 이후 FileCleanupScheduler가 물리 파일 + DB 삭제 수행
     *
     * ※ detachFiles와 동일하게 updatedAt을 갱신해 고아 시점 기준 24시간 유예를 보장한다.
     */
    @Modifying
    @Query("update FileEntity f set f.refId = 0, f.updatedAt = CURRENT_TIMESTAMP where f.refId in :refIds")
    int detachFilesByRefIds(@Param("refIds") List<Long> refIds);
}
