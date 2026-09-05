package com.vote.security.repository;

import com.vote.security.entity.RefreshEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshRepository extends JpaRepository<RefreshEntity, Long> {

    void deleteByToken(String token);

    RefreshEntity findByToken(String token);
}
