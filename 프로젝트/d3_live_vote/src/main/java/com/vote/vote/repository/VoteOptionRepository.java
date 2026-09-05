package com.vote.vote.repository;

import com.vote.vote.entity.VoteOptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoteOptionRepository extends JpaRepository<VoteOptionEntity, Long> {
}
