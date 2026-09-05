package com.shop.goods.jwt.repository;

import com.shop.goods.jwt.entity.RefreshEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshRepository extends JpaRepository<RefreshEntity, Long> {

    RefreshEntity findByToken(String token);

    void deleteByToken(String token);
}
