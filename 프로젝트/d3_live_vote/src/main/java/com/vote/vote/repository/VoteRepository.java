package com.vote.vote.repository;

import com.vote.vote.entity.VoteEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoteRepository extends JpaRepository<VoteEntity, Long> {

    Optional<VoteEntity> findByShareCode(String shareCode);

    boolean existsByShareCode(String shareCode);

    List<VoteEntity> findByOwnerUsernameOrderByIdDesc(String username);  // owner.username 경로 탐색
}
