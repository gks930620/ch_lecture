package com.daily.photo.comment.repository;

import com.daily.photo.comment.CommentEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    // 한 사진의 댓글 목록 (오래된 순). 작성자 이름이 필요하므로 join fetch — 댓글마다 회원 조회가 따로 나가는 N+1 방지.
    @Query("select c from CommentEntity c join fetch c.writer where c.photo.id = :photoId order by c.id asc")
    List<CommentEntity> findByPhotoId(@Param("photoId") Long photoId);

    /**
     * [N+1 방지 ④] 이번 페이지 사진들의 댓글 수를 한 번의 쿼리로 집계 (좋아요 수와 같은 패턴).
     * 반환 Object[]: [0]=photoId(Long), [1]=count(Long)
     */
    @Query("select c.photo.id, count(c) from CommentEntity c "
        + "where c.photo.id in :photoIds group by c.photo.id")
    List<Object[]> countByPhotoIds(@Param("photoIds") List<Long> photoIds);
}
