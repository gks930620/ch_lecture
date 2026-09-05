package com.vote.vote.repository;

import com.vote.vote.entity.BallotEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BallotRepository extends JpaRepository<BallotEntity, Long> {

    // (투표, uuid)로 이미 참여했는지 — 중복 참여 1차 확인용
    boolean existsByVoteIdAndVoterUuid(Long voteId, String voterUuid);

    // 보기별 득표 수 (보기 5개 이하라 단순 count 반복으로 충분)
    long countByOptionId(Long optionId);

    // 투표 전체 참여 수
    long countByVoteId(Long voteId);
}
