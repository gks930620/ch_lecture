package com.moyeora.user.dto;

import com.moyeora.user.UserEntity;
import lombok.*;

import java.util.List;

/**
 * 인증된 사용자 정보 DTO (세션 저장용)
 *
 * Entity를 직접 세션에 저장하지 않는 이유:
 *   1) Entity는 JPA가 관리하는 영속성 객체 — 세션에 넣으면 예기치 않은 동작 가능
 *   2) password 같은 민감 정보가 세션에 저장되면 보안 위험
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionUserDTO {

    private Long id;              // 사용자 PK
    private String username;      // 로그인 ID
    private String email;
    private String nickname;      // 화면 표시용
    private List<String> roles;   // 권한 목록 (예: ["USER"])
    private String provider;      // OAuth2 provider (폼 로그인 시 null)
    // ※ password는 의도적으로 제외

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
