package com.ch.basic.community.repository;

import com.ch.basic.community.CommunityEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 커뮤니티 Repository — JPA 기본 CRUD + QueryDSL 커스텀 쿼리
 *
 * JpaRepository: 기본 CRUD (save, findById, findAll, delete 등)
 * CommunityRepositoryCustom: QueryDSL 동적 검색 쿼리 (searchCommunity)
 *
 * 두 인터페이스를 동시에 상속 → Spring이 자동으로 구현체 조합
 *
 * ※ 게시글은 하드 삭제 방식이므로 isDeleted 조건 불필요
 *   → JPA 기본 findById()만으로 충분
 */
@Repository
public interface CommunityRepository extends JpaRepository<CommunityEntity, Long>, CommunityRepositoryCustom {

    /**
     * 조회수 1 증가 — DB가 직접 더하게 한다.
     *
     * entity.viewCount++ (읽기 → 자바에서 +1 → 저장) 방식의 문제 두 가지를 피한다.
     *   1) 동시에 조회하면 둘 다 같은 값을 읽어 하나가 사라진다 (갱신 유실)
     *   2) @PreUpdate가 실행돼, 읽기만 했는데 수정일시(updatedAt)가 바뀐다
     *
     * @return 바뀐 행 수 (0이면 없는 글)
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update CommunityEntity c set c.viewCount = c.viewCount + 1 where c.id = :id")
    int increaseViewCount(@Param("id") Long id);
}
