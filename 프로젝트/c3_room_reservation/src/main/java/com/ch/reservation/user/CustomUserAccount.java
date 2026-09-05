package com.ch.reservation.user;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Spring Security의 UserDetails 구현체 — 세션에 저장되는 로그인 사용자 정보
 *
 * Entity를 그대로 세션에 넣지 않고, 필요한 값만 복사해서 담는다.
 * (Entity는 JPA가 관리하는 객체라 세션에 넣으면 예기치 않은 동작 가능)
 */
public class CustomUserAccount implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;   // Security 인증 비교용 (BCrypt 해시)
    private final String nickname;
    private final String role;       // "ROLE_STUDENT" 또는 "ROLE_ADMIN"

    /** Entity → CustomUserAccount 변환 (정적 팩토리 메서드) */
    public static CustomUserAccount from(UserEntity entity) {
        return new CustomUserAccount(
                entity.getId(),
                entity.getUsername(),
                entity.getPassword(),
                entity.getNickname(),
                entity.getRole()
        );
    }

    private CustomUserAccount(Long id, String username, String password, String nickname, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nickname = nickname;
        this.role = role;
    }

    // ─── UserDetails 인터페이스 구현 ───

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String getPassword() {
        return password;
    }

    /**
     * 권한 목록 반환 — "ROLE_ADMIN" 문자열이 곧 권한이 된다.
     * SecurityConfig의 hasRole("ADMIN")은 이 목록에 "ROLE_ADMIN"이 있는지 확인한다.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    // ─── 커스텀 getter — Controller에서 @AuthenticationPrincipal로 주입받아 사용 ───

    public Long getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }

    public String getRole() {
        return role;
    }
}
