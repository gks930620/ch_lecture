package com.example.market.user.dto;

import com.example.market.user.UserEntity;
import lombok.*;

import java.util.List;

/**
 * 세션에 저장되는 사용자 정보 DTO
 *
 * Entity를 세션에 직접 넣지 않는 이유:
 *   - password 같은 민감 정보가 세션에 저장되면 안 됨
 *   - Entity는 JPA가 관리하는 객체라 세션 저장에 부적합
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionUserDTO {

    private Long id;
    private String username;
    private String email;
    private String nickname;
    private List<String> roles;
    private String provider;

    public static SessionUserDTO from(UserEntity entity) {
        return SessionUserDTO.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .email(entity.getEmail())
                .nickname(entity.getNickname())
                .roles(List.of(entity.getRoles().split(",")))
                .provider(entity.getProvider())
                .build();
    }
}
