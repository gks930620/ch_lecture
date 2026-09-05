package com.daily.photo.photo.repository;

import com.daily.photo.photo.PhotoEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PhotoRepository extends JpaRepository<PhotoEntity, Long> {

    /**
     * 피드 목록 조회 (최신순).
     *
     * [왜 join fetch 인가 — N+1 방지 ①]
     * 피드 카드에는 작성자 이름(p.writer.username)이 필요하다.
     * 그냥 findAll로 사진 10개를 가져온 뒤 각 사진의 writer를 꺼내면,
     * writer가 LAZY라서 사진마다 회원 조회 SELECT가 따로 나간다 → 1 + 10 = 11번 쿼리 (N+1).
     * join fetch로 사진과 작성자를 한 번의 조인 쿼리로 같이 가져오면 딱 1번으로 끝난다.
     *
     * [왜 Slice 인가]
     * 무한 스크롤은 전체 페이지 수가 필요 없다. Slice는 count 쿼리를 안 날리고
     * (요청한 개수+1)개를 조회해 다음 페이지 존재 여부(hasNext)만 알려준다.
     */
    @Query("select p from PhotoEntity p join fetch p.writer order by p.id desc")
    Slice<PhotoEntity> findFeed(Pageable pageable);

    /**
     * 내 프로필용 — 내가 올린 사진 (최신순). 작성자는 나 자신이지만 DTO 변환 코드를
     * 피드와 공유하기 위해 같은 모양(join fetch)으로 조회한다.
     */
    @Query("select p from PhotoEntity p join fetch p.writer where p.writer.id = :writerId order by p.id desc")
    List<PhotoEntity> findMyPhotos(@Param("writerId") Long writerId);

    /**
     * "오늘 이미 올렸는지" 판단 — 하루 1장 규칙.
     * 오늘 0시(start) 이상 ~ 내일 0시(end) 미만 사이에 내 사진이 있는지만 확인한다.
     */
    boolean existsByWriterIdAndCreatedDateGreaterThanEqualAndCreatedDateLessThan(
        Long writerId, LocalDateTime start, LocalDateTime end);
}
