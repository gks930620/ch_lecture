package com.example.market.common.config;

import com.example.market.user.CustomOAuth2UserService;
import com.example.market.user.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 설정
 *
 * 접근 규칙 (스펙):
 *   - 비로그인: 목록·상세 구경만 가능
 *   - 로그인해야 가능: 물품 등록, 내 물품 관리, 채팅
 */
@Slf4j
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final CustomOAuth2UserService customOAuth2UserService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        // ── URL별 접근 권한 ──
        // ※ 위에서부터 순서대로 매칭되므로, 구체적인 경로(/items/new)를 넓은 경로(/items/**)보다 먼저 쓴다
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/signup").permitAll()
                .requestMatchers("/uploads/**", "/h2-console/**").permitAll()   // 업로드 이미지, H2 콘솔
                .requestMatchers("/ws-stomp/**").permitAll()                    // SockJS 핸드셰이크
                .requestMatchers("/items/new", "/items/my").authenticated()     // 등록·내 물품 관리는 로그인 필수
                .requestMatchers("/items/*/edit", "/items/*/status").authenticated()
                .requestMatchers("/chat/**").authenticated()                    // 채팅은 로그인 필수
                .anyRequest().permitAll()                                       // 목록·상세는 구경 가능
        );

        // ── 폼 로그인 ──
        http.formLogin(auth -> auth
                .loginPage("/login")
                .loginProcessingUrl("/loginProc")   // Security가 처리 (Controller 불필요)
                .defaultSuccessUrl("/")
                .failureUrl("/login?error=true")
                .permitAll()
        );

        // ── 폼 로그인 사용자 조회 ──
        http.userDetailsService(customUserDetailsService);

        // ── OAuth2 카카오 로그인 ──
        // .env에 KAKAO_CLIENT_ID가 없어도(placeholder 기본값) 이 설정 자체는 문제없이 부팅된다.
        // 그 경우 로그인 화면에서 카카오 버튼이 숨겨져 폼 로그인만 쓰게 된다.
        http.oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .defaultSuccessUrl("/")
                .failureHandler((request, response, exception) -> {
                    log.error("OAuth2 로그인 실패: {}", exception.getMessage());
                    response.sendRedirect("/login?error=true");
                })
                .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
        );

        // ── 로그아웃 ──
        http.logout(auth -> auth
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
        );

        // CSRF 비활성화 (학습용)
        http.csrf(auth -> auth.disable());

        // H2 콘솔이 iframe으로 뜨는 것 허용
        http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }
}
