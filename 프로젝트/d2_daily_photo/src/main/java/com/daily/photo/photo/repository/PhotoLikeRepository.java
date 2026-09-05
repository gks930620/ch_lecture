package com.daily.photo.photo.repository;

import com.daily.photo.photo.PhotoLikeEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PhotoLikeRepository extends JpaRepository<PhotoLikeEntity, Long> {

    // 좋아요 토글용 — 이 사람이 이 사진에 누른 기록이 있는지
    Optional<PhotoLikeEntity> findByUserIdAndPhotoId(Long userId, Long photoId);

    // 단건(토글 직후) 좋아요 수
    long countByPhotoId(Long photoId);

    /**
     * [N+1 방지 ②] 이번 페이지 사진들(photoIds)의 좋아요 수를 "한 번의 쿼리"로 집계.
     * 사진마다 countByPhotoId를 호출하면 10개면 10번 쿼리가 나간다 (N+1).
     * IN + GROUP BY 로 묶으면 (photoId, count) 목록이 쿼리 1번에 다 나온다.
     * 반환 Object[]: [0]=photoId(Long), [1]=count(Long)
     */
    @Query("select l.photo.id, count(l) from PhotoLikeEntity l "
        + "where l.photo.id in :photoIds group by l.photo.id")
    List<Object[]> countByPhotoIds(@Param("photoIds") List<Long> photoIds);

    /**
     * [N+1 방지 ③] 이번 페이지 사진들 중 "내가 좋아요 누른 사진 id 목록"을 한 번에 조회.
     * 사진마다 exists 쿼리를 날리는 대신, IN 으로 묶어 쿼리 1번으로 끝낸다.
     */
    @Query("select l.photo.id from PhotoLikeEntity l "
        + "where l.user.id = :userId and l.photo.id in :photoIds")
    List<Long> findLikedPhotoIds(@Param("userId") Long userId, @Param("photoIds") List<Long> photoIds);
}
