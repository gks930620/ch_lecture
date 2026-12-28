package com.test.test.jwt.model;

import java.util.Map;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;

public enum OAuthProvider {
    GOOGLE("google") {
        @Override
        public UserDTO toUserEntity(Map<String, Object> attributes, PasswordEncoder passwordEncoder) {
            UserDTO user = new UserDTO();
            user.setProvider(this.getRegistrationId());
            user.setUsername(this.getRegistrationId()+(String) attributes.get("sub"));  //google15432323
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            user.setEmail((String) attributes.get("email"));
            user.setNickname((String) attributes.get("name"));
            user.getRoles().add("USER");
            return user;
        }
    },
    KAKAO("kakao") {
        @Override
        public UserDTO toUserEntity(Map<String, Object> attributes, PasswordEncoder passwordEncoder) {
            // 카카오 데이터 계층 구조 분해
            Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
            Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");
            Long id = (Long) attributes.get("id");

            UserDTO user = new UserDTO();
            user.setProvider(this.getRegistrationId());
            user.setUsername(this.getRegistrationId() + id);
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            user.setEmail((String) kakaoAccount.get("email"));
            user.setNickname((String) profile.get("nickname")); // profile 안에서 nickname 추출
            user.getRoles().add("USER");
            return user;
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
    public abstract UserDTO toUserEntity(Map<String, Object> attributes, PasswordEncoder passwordEncoder);

}