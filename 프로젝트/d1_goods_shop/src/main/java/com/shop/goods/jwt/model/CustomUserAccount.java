package com.shop.goods.jwt.model;

import com.shop.goods.jwt.entity.UserEntity;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
public class CustomUserAccount implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final List<String> roles;   // 예: [ROLE_USER, ROLE_ADMIN]

    private CustomUserAccount(Long id, String username, String password, List<String> roles) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.roles = roles;
    }

    // Entity → 인증 객체 변환. roles는 콤마 문자열을 split
    public static CustomUserAccount from(UserEntity userEntity) {
        List<String> roleList = (userEntity.getRoles() == null || userEntity.getRoles().isBlank())
            ? Collections.emptyList()
            : Arrays.stream(userEntity.getRoles().split(","))
                .map(String::trim)
                .toList();

        return new CustomUserAccount(
            userEntity.getId(),
            userEntity.getUsername(),
            userEntity.getPassword(),
            roleList
        );
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // "ROLE_ADMIN" 을 그대로 권한으로 등록 → SecurityConfig의 hasRole("ADMIN")과 매칭된다
        return roles.stream()
            .map(SimpleGrantedAuthority::new)
            .toList();
    }
}
