package com.security.jwt.model;

import com.security.jwt.entity.UserEntity;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;

public enum OAuthProvider {
    GOOGLE("google") {
        @Override
        public UserEntity toUserEntity(Map<String, Object> attributes, PasswordEncoder passwordEncoder) {
            UserEntity user = new UserEntity();
            user.setProvider(this.getRegistrationId());
            user.setUsername(extractUsername(attributes));  //google15432323
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString())); // 예측 불가능한 랜덤 비밀번호
            user.setEmail(extractEmail(attributes));
            user.setNickname(extractNickname(attributes));
            user.setRoles("USER");
            return user;
        }
        @Override
        public String extractUsername(Map<String, Object> attributes) {
            return getRegistrationId() + (String) attributes.get("sub");
        }
        @Override
        public String extractEmail(Map<String, Object> attributes) {
            return (String) attributes.get("email");
        }
        @Override
        public String extractNickname(Map<String, Object> attributes) {
            return (String) attributes.get("name");
        }
    },
    KAKAO("kakao") {
        @Override
        public UserEntity toUserEntity(Map<String, Object> attributes, PasswordEncoder passwordEncoder) {
            UserEntity user = new UserEntity();
            user.setProvider(this.getRegistrationId());  //kakao
            user.setUsername(extractUsername(attributes));  //kakao15432323
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString())); // 예측 불가능한 랜덤 비밀번호
            user.setEmail(extractEmail(attributes));
            user.setNickname(extractNickname(attributes));
            user.setRoles("USER");
            return user;
        }
        @Override
        public String extractUsername(Map<String, Object> attributes) {
            // JSON 숫자는 크기에 따라 Integer로도 Long으로도 온다 → 캐스팅하지 않고 문자열로 이어 붙인다
            return getRegistrationId() + attributes.get("id");
        }
        @Override
        public String extractEmail(Map<String, Object> attributes) {
            // 사용자가 이메일 제공에 동의하지 않으면 값이 없다 → null
            Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
            return kakaoAccount == null ? null : (String) kakaoAccount.get("email");
        }
        @Override
        public String extractNickname(Map<String, Object> attributes) {
            // 닉네임 제공에 동의하지 않으면 kakao_account나 profile 자체가 없을 수 있다 → 기본 닉네임
            Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
            Map<String, Object> profile = kakaoAccount == null ? null : (Map<String, Object>) kakaoAccount.get("profile");
            String nickname = profile == null ? null : (String) profile.get("nickname");
            return nickname != null ? nickname : "카카오사용자";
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
     * 소셜 회원의 아이디는 "제공자 이름 + 회원번호"(kakao1234...)로 만들어진다.
     * 누군가 그 형식의 아이디로 먼저 일반 가입해 두면, 나중에 진짜 주인이 소셜 로그인을 할 때
     * 그 사람이 비밀번호를 아는 계정으로 들어가게 된다(계정 선점). 그래서 이 형식은 일반 가입에서 막는다.
     */
    public static boolean isReservedUsername(String username) {
        return username != null && username.matches("(?i)(kakao|google)\\d.*");
    }

    public static OAuthProvider from(String registrationId) {
        for (OAuthProvider provider : OAuthProvider.values()) {
            if (provider.getRegistrationId().equalsIgnoreCase(registrationId)) { //대소문자구분없이.
                return provider;
            }
        }
        throw new IllegalArgumentException("Unknown provider: " + registrationId);
    }
    public abstract UserEntity toUserEntity(Map<String, Object> attributes, PasswordEncoder passwordEncoder);
    public abstract String extractUsername(Map<String, Object> attributes);
    public abstract String extractEmail(Map<String, Object> attributes);
    public abstract String extractNickname(Map<String, Object> attributes);

}