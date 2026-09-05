package com.shop.goods.jwt.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 발급한 Refresh Token을 DB에 저장한다.
 * - 로그아웃하면 삭제 → 삭제된 토큰으로는 재발급 불가 (서버가 Refresh Token을 무효화할 수 있는 이유)
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class RefreshEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private UserEntity userEntity;

    @Column(unique = true, length = 512)
    private String token;
}
