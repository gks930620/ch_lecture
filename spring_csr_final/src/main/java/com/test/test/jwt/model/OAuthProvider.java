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
            // 동의하지 않은 항목은 응답에 없을 수 있으므로 null을 대비한다
            Map<String, Object> profile = kakaoAccount == null ? null : (Map<String, Object>) kakaoAccount.get("profile");
            String nickname = profile == null ? null : (String) profile.get("nickname");

            UserDTO user = new UserDTO();
            user.setProvider(this.getRegistrationId());
            user.setUsername(this.getRegistrationId() + attributes.get("id"));  // 숫자 크기에 따라 Integer/Long 둘 다 올 수 있다
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            user.setEmail(kakaoAccount == null ? null : (String) kakaoAccount.get("email"));
            user.setNickname(nickname != null ? nickname : "카카오사용자");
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