package com.test.test.community.repository;

import com.test.test.community.CommunityEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CommunityRepository extends JpaRepository<CommunityEntity, Long>, CommunityRepositoryCustom {

    /**
     * 삭제되지 않은 게시글 조회 (수정/삭제 시 사용)
     */
    Optional<CommunityEntity> findByIdAndIsDeletedFalse(Long id);

    /**
     * 조회수 1 증가 — DB가 직접 더하게 한다.
     * 엔티티를 읽어 +1 한 뒤 저장하면 동시 조회 때 증가분이 사라지고, @PreUpdate 때문에 수정일시까지 바뀐다.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update CommunityEntity c set c.viewCount = c.viewCount + 1 where c.id = :id and c.isDeleted = false")
    int increaseViewCount(@Param("id") Long id);
}

