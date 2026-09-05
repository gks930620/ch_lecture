package com.example.market.user;

import jakarta.persistence.*;
import lombok.*;

/**
 * 회원 엔티티 — users 테이블
 */
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;  // 로그인 ID

    @Column(nullable = false)
    private String password;  // BCrypt 해시 저장

    private String email;

    private String nickname;  // 화면에 표시되는 닉네임

    // OAuth2 로그인 시 provider 이름 (kakao 등). 폼 로그인 회원은 null
    private String provider;

    // 권한 — 쉼표 구분 문자열 (예: "USER", "ADMIN,USER")
    @Column(nullable = false)
    @Builder.Default
    private String roles = "USER";

    /** 비밀번호 변경 (DataInitializer의 시드 인코딩에 사용) */
    public void updatePassword(String encodedPassword) {
        this.password = encodedPassword;
    }
}
