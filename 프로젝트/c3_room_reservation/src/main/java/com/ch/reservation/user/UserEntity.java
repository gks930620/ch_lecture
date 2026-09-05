package com.ch.reservation.user;

import jakarta.persistence.*;
import lombok.*;

/**
 * 사용자 엔티티 — users 테이블
 *
 * role은 "ROLE_STUDENT" 또는 "ROLE_ADMIN" 하나만 저장한다.
 * Spring Security의 hasRole("ADMIN")은 "ROLE_ADMIN" 권한을 찾으므로
 * DB에도 ROLE_ 접두사를 붙여 저장한다.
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
    private String username;   // 로그인 ID

    @Column(nullable = false)
    private String password;   // BCrypt 해시값 저장

    @Column(nullable = false)
    private String nickname;   // 화면 표시용 이름

    @Column(nullable = false)
    private String role;       // "ROLE_STUDENT" 또는 "ROLE_ADMIN"

    /** 비밀번호 변경 — BCrypt 인코딩된 값으로 교체 (DataInitializer에서 사용) */
    public void updatePassword(String encodedPassword) {
        this.password = encodedPassword;
    }
}
