package com.moyeora.user;

import com.moyeora.user.dto.SessionUserDTO;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Spring Security의 UserDetails + OAuth2User 통합 구현체
 *
 * 폼 로그인과 OAuth2 로그인에서 같은 타입을 쓰기 위해 두 인터페이스를 함께 구현한다.
 * (따로 구현하면 Controller에서 instanceof 분기가 필요해진다)
 *
 * 내부는 SessionUserDTO를 재사용 (Entity를 세션에 직접 저장하지 않는다).
 */
public class CustomUserAccount implements UserDetails, OAuth2User {

    private final SessionUserDTO sessionUser;      // 세션 사용자 정보
    private final String password;                  // Security 인증용
    private final Map<String, Object> attributes;   // OAuth2 전용 (폼 로그인 시 null)

    /** 일반 폼 로그인용 */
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

    // ─── UserDetails 구현 ───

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

    // ─── OAuth2User 구현 ───

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public String getName() {
        return getUsername();
    }

    // ─── 커스텀 getter (SessionUserDTO에 위임) ───

    public Long getId() {
        return sessionUser.getId();
    }

    public String getNickname() {
        return sessionUser.getNickname();
    }

    public String getEmail() {
        return sessionUser.getEmail();
    }

    public List<String> getRoles() {
        return sessionUser.getRoles();
    }

    public String getProvider() {
        return sessionUser.getProvider();
    }
}
