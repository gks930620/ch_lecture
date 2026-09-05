package com.moyeora.user;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

/**
 * 사용자 엔티티 — users 테이블
 *
 * @SQLRestriction: 모든 JPA 조회에 is_deleted=false 조건이 자동으로 붙는다 (소프트 삭제)
 */
@Entity
@Table(name = "users")
@SQLRestriction("is_deleted = false")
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
    private String password;  // BCrypt 해시값 저장

    private String email;

    private String nickname;  // 화면에 표시되는 이름

    // OAuth2 로그인 시 provider 이름 (kakao, google) — 폼 로그인 회원은 null
    private String provider;

    // 권한 — 쉼표 구분 문자열 (예: "USER", "ADMIN,USER")
    @Column(nullable = false)
    @Builder.Default
    private String roles = "USER";

    @Column(nullable = false)
    @Builder.Default
    private Boolean isDeleted = false;

    /** 비밀번호 변경 — BCrypt 인코딩된 값으로 업데이트 */
    public void updatePassword(String encodedPassword) {
        this.password = encodedPassword;
    }
}
