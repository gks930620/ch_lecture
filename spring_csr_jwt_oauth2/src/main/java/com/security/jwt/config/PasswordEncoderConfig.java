package com.security.jwt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * PasswordEncoder(BCrypt) Bean 등록
 *
 * SecurityConfig 안에 두지 않고 별도 클래스로 뺀 이유(순환참조 방지):
 *   SecurityConfig는 생성자로 CustomOAuth2UserService를 주입받는다.
 *   그런데 CustomOAuth2UserService도 PasswordEncoder가 필요해졌다.
 *   PasswordEncoder Bean이 SecurityConfig 안에 있으면
 *   SecurityConfig → CustomOAuth2UserService → PasswordEncoder → SecurityConfig 로 사이클이 생겨
 *   Spring Boot 2.6+ 에서는 기동 자체가 실패한다.
 *   → 아무 것도 주입받지 않는 이 클래스로 옮기면 사이클이 끊긴다.
 *   (spring_ssr_security_oauth2, spring_csr_final도 같은 이유로 PasswordEncoderConfig를 분리해 두었다)
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
