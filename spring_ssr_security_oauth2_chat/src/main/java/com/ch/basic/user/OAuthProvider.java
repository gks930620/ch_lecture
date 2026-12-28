package com.ch.basic.user;

import java.util.Map;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * OAuth2 Provider별 유저정보 → UserEntity 변환 로직
 *
 * 각 OAuth2 Provider(카카오, 구글 등)마다 유저정보(attributes)의 구조가 다르므로
 * Provider별로 변환 로직을 분리한다.
 *
 * ※ security_oauth2 프로젝트와 동일한 역할이지만
 *    이 프로젝트의 UserEntity는 Builder 패턴 + roles가 쉼표 구분 String인 점이 다름
 *
 * attributes 구조 예시:
 *
 * 구글:
 * {
 *     "sub": "112233445566778899001",
 *     "name": "John Doe",
 *     "email": "johndoe@gmail.com",
 *     ...
 * }
 *
 * 카카오:
 * {
 *     "id": 1234567890,     ← 숫자(보통 Long, 값 크기에 따라 Integer로 올 수도 있음)
 *     "kakao_account": {
 *         "email": "user@example.com"
 *     },
 *     "properties": {
 *         "nickname": "홍길동"
 *     }
 * }
 */
public enum OAuthProvider {

    GOOGLE("google") {
        @Override
        public UserEntity toUserEntity(Map<String, Object> attributes, PasswordEncoder passwordEncoder) {
            return UserEntity.builder()
                    .provider(this.getRegistrationId())
                    .username(this.getRegistrationId() + attributes.get("sub"))   // google112233...
                    // OAuth2 사용자는 폼 로그인 비밀번호를 쓰지 않지만 password 컬럼이 NOT NULL이라 값은 채워야 한다.
                    // "oauth2user" 같은 고정 문자열을 넣으면, 그 값이 어딘가에서 BCrypt로 인코딩되는 순간
                    // "아이디 google123.. / 비번 oauth2user"로 폼 로그인이 뚫린다(누구나 아는 비밀번호가 되므로).
                    // → 아무도 모르는 랜덤값(UUID)을 인코딩해서 넣는다. 로그인에 쓸 수 없는 비밀번호가 된다.
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .email((String) attributes.get("email"))
                    .nickname((String) attributes.get("name"))
                    .roles("USER")
                    .build();
        }
    },

    KAKAO("kakao") {
        @Override
        @SuppressWarnings("unchecked")
        public UserEntity toUserEntity(Map<String, Object> attributes, PasswordEncoder passwordEncoder) {
            Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
            Map<String, Object> properties = (Map<String, Object>) attributes.get("properties");
            // 카카오 id는 큰 숫자라 보통 Long으로 오지만, JSON 숫자 크기에 따라 Integer로 올 수도 있음
            // → username은 어차피 문자열로 이어붙이므로 Number로 받아 String.valueOf로 안전하게 처리 (ClassCastException 방지)
            String id = String.valueOf(attributes.get("id"));

            // email, nickname은 동의항목에 따라 null일 수 있음 → null-safe 처리
            String email = (kakaoAccount != null) ? (String) kakaoAccount.get("email") : null;
            String nickname = (properties != null) ? (String) properties.get("nickname") : null;
            if (nickname == null && kakaoAccount != null) {
                // properties에 없으면 kakao_account.profile.nickname에서 시도
                Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");
                if (profile != null) {
                    nickname = (String) profile.get("nickname");
                }
            }

            return UserEntity.builder()
                    .provider(this.getRegistrationId())
                    .username(this.getRegistrationId() + id)   // kakao1234567890
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))  // GOOGLE 주석 참고 — 로그인 불가능한 랜덤 비밀번호
                    .email(email)
                    .nickname(nickname != null ? nickname : "카카오사용자")  // 닉네임 없으면 기본값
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

    /**
     * registrationId 문자열("google", "kakao")로 enum 찾기
     * application.yml의 registration 이름과 매칭
     */
    /**
     * 소셜 회원의 아이디는 "제공자 이름 + 회원번호"(kakao1234...)로 만들어진다.
     * 누군가 그 형식의 아이디로 먼저 일반 가입해 두면, 나중에 진짜 주인이 소셜 로그인을 할 때
     * 그 사람이 비밀번호를 아는 계정으로 들어가게 된다(계정 선점). 그래서 이 형식은 일반 가입에서 막는다.
     */
    public static boolean isReservedUsername(String username) {
        return username != null && username.matches("(?i)(kakao|google)\\d.*");
    }

    public static OAuthProvider from(String registrationId) {
        for (OAuthProvider provider : OAuthProvider.values()) {
            if (provider.getRegistrationId().equalsIgnoreCase(registrationId)) {
                return provider;
            }
        }
        throw new IllegalArgumentException("Unknown OAuth provider: " + registrationId);
    }

    /**
     * OAuth2 attributes → UserEntity 변환
     * Provider마다 attributes 구조가 다르므로 각 enum 상수에서 구현
     */
    public abstract UserEntity toUserEntity(Map<String, Object> attributes, PasswordEncoder passwordEncoder);
}

