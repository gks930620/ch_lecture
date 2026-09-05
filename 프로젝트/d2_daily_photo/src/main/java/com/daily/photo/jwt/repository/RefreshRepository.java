package com.daily.photo.jwt.repository;

import com.daily.photo.jwt.entity.RefreshEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshRepository extends JpaRepository<RefreshEntity, Long> {
    void deleteByToken(String token);
    RefreshEntity findByToken(String token);
}
