package com.moyeora.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    // 쿼리 메서드: SELECT * FROM users WHERE username = ?
    Optional<UserEntity> findByUsername(String username);
}
