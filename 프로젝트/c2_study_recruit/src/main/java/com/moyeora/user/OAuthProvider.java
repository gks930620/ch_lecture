package com.moyeora.user;

import java.util.Map;

/**
 * OAuth2 Provider별 유저정보(attributes) → UserEntity 변환
 *
 * Provider마다 응답 구조가 다르므로 enum 상수별로 변환 로직을 나눈다.
 *
 * 구글: { "sub": "112233...", "name": "홍길동", "email": "...@gmail.com" }
 * 카카오: { "id": 1234567890, "kakao_account": { "email": ..., "profile": {...} }, "properties": { "nickname": ... } }
 */
public enum OAuthProvider {

    GOOGLE("google") {
        @Override
        public UserEntity toUserEntity(Map<String, Object> attributes) {
            return UserEntity.builder()
                    .provider(this.getRegistrationId())
                    .username(this.getRegistrationId() + attributes.get("sub"))   // google112233...
                    .password("oauth2user")   // OAuth2 사용자는 폼 로그인 검증을 하지 않아 사용되지 않는 값.
                                              // password 컬럼이 NOT NULL이라 채워두는 더미값일 뿐이다.
                    .email((String) attributes.get("email"))
                    .nickname((String) attributes.get("name"))
                    .roles("USER")
                    .build();
        }
    },

    KAKAO("kakao") {
        @Override
        @SuppressWarnings("unchecked")
        public UserEntity toUserEntity(Map<String, Object> attributes) {
            Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
            Map<String, Object> properties = (Map<String, Object>) attributes.get("properties");
            // 카카오 id는 숫자 크기에 따라 Long/Integer로 올 수 있음 → String.valueOf로 안전하게 처리
            String id = String.valueOf(attributes.get("id"));

            // email, nickname은 동의항목에 따라 null일 수 있음 → null-safe 처리
            String email = (kakaoAccount != null) ? (String) kakaoAccount.get("email") : null;
            String nickname = (properties != null) ? (String) properties.get("nickname") : null;
            if (nickname == null && kakaoAccount != null) {
                Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");
                if (profile != null) {
                    nickname = (String) profile.get("nickname");
                }
            }

            return UserEntity.builder()
                    .provider(this.getRegistrationId())
                    .username(this.getRegistrationId() + id)   // kakao1234567890
                    .password("oauth2user")   // GOOGLE 주석 참고
                    .email(email)
                    .nickname(nickname != null ? nickname : "카카오사용자")
                    .roles("USER")
                    .build();
        }
    };

    private final String registrationId;

    OAuthProvider(String registrationId) {
        this.registrationId = registrationId;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public static OAuthProvider from(String registrationId) {
        for (OAuthProvider provider : OAuthProvider.values()) {
            if (provider.getRegistrationId().equalsIgnoreCase(registrationId)) {
                return provider;
            }
        }
        throw new IllegalArgumentException("Unknown OAuth provider: " + registrationId);
    }

    public abstract UserEntity toUserEntity(Map<String, Object> attributes);
}
