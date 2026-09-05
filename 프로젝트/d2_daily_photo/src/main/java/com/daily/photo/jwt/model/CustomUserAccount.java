package com.daily.photo.jwt.model;

import com.daily.photo.jwt.entity.UserEntity;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

//spring_csr_jwt_access_refresh 강의의 CustomUserAccount 에 id만 추가.
//id를 추가한 이유: 좋아요/댓글에서 "누가 눌렀는지"를 DB의 user id로 다루는 게 편해서.
@Getter
public class CustomUserAccount implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final List<String> roles;

    private CustomUserAccount(Long id, String username, String password, List<String> roles) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.roles = roles;
    }

    // Entity → DTO 변환. roles split 처리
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
        return roles.stream()
            .map(SimpleGrantedAuthority::new)
            .toList();
    }
}
