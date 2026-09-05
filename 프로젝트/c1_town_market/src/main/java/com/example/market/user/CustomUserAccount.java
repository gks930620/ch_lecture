package com.example.market.user;

import com.example.market.user.dto.SessionUserDTO;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

/**
 * UserDetails + OAuth2User 통합 구현체
 *
 * 폼 로그인과 카카오 로그인에서 같은 타입을 쓰기 위해 두 인터페이스를 동시에 구현한다.
 * 덕분에 Controller에서 @AuthenticationPrincipal CustomUserAccount 하나로 처리 가능.
 */
public class CustomUserAccount implements UserDetails, OAuth2User {

    private final SessionUserDTO sessionUser;      // 세션에 저장되는 사용자 정보
    private final String password;                  // Security 인증용
    private final Map<String, Object> attributes;   // OAuth2 전용 (폼 로그인 시 null)

    /** 폼 로그인용 */
    public static CustomUserAccount from(UserEntity entity) {
        return new CustomUserAccount(SessionUserDTO.from(entity), entity.getPassword(), null);
    }

    /** OAuth2 로그인용 */
    public static CustomUserAccount of(UserEntity entity, Map<String, Object> attributes) {
        return new CustomUserAccount(SessionUserDTO.from(entity), entity.getPassword(), attributes);
    }

    private CustomUserAccount(SessionUserDTO sessionUser, String password, Map<String, Object> attributes) {
        this.sessionUser = sessionUser;
        this.password = password;
        this.attributes = attributes;
    }

    // ─── UserDetails ───

    @Override
    public String getUsername() {
        return sessionUser.getUsername();
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Collection<GrantedAuthority> collection = new ArrayList<>();
        for (String role : sessionUser.getRoles()) {
            collection.add(() -> role);
        }
        return collection;
    }

    // ─── OAuth2User ───

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public String getName() {
        return getUsername();
    }

    // ─── 커스텀 getter (Controller/Thymeleaf에서 사용) ───

    public Long getId() {
        return sessionUser.getId();
    }

    public String getNickname() {
        return sessionUser.getNickname();
    }
}
