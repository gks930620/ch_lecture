package com.moyeora.common.config;

import com.moyeora.user.CustomOAuth2UserService;
import com.moyeora.user.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 설정
 *
 * 접근 정책:
 *   - 모집글 목록/상세는 비로그인도 "구경"할 수 있다.
 *   - 글 작성, 신청, 신청자 관리, 내 스터디, 채팅은 로그인 필수.
 *   - 로그인은 폼 로그인이 기본이고, OAuth2(카카오/구글)는 키를 넣으면 함께 동작한다.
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
        // ※ 위에서부터 순서대로 매칭된다. "/studies/new"(작성 폼)를
        //    "/studies/*"(상세 permitAll)보다 먼저 선언해야 로그인 요구가 적용된다.
        http.authorizeHttpRequests((auth) -> auth
                .requestMatchers("/", "/login", "/signup").permitAll()
                .requestMatchers("/error").permitAll()   // 에러 페이지 forward 경로 — 막으면 에러 대신 로그인으로 튕긴다
                .requestMatchers("/css/**", "/h2-console/**").permitAll()
                .requestMatchers("/ws-stomp/**").permitAll()   // SockJS 핸드셰이크 URL
                .requestMatchers("/studies/new").authenticated()
                .requestMatchers(HttpMethod.GET, "/studies", "/studies/*").permitAll()  // 목록·상세는 비로그인 구경 가능
                .anyRequest().authenticated()   // 그 외(신청, 승인/거절, 내 스터디, 채팅 등)는 로그인 필수
        );

        // ── 일반 폼 로그인 ──
        http.formLogin(auth -> auth
                .loginPage("/login")
                .loginProcessingUrl("/loginProc")   // form action URL (Controller 불필요 — Security가 처리)
                .defaultSuccessUrl("/")
                .failureUrl("/login?error=true")
                .permitAll()
        );

        // ── 일반 폼 로그인 사용자 처리 ──
        http.userDetailsService(customUserDetailsService);

        // ── OAuth2 로그인 (키가 없으면 버튼만 동작하지 않을 뿐, 부팅에는 영향 없음) ──
        http.oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .defaultSuccessUrl("/")
                .failureHandler((request, response, exception) -> {
                    log.error("OAuth2 로그인 실패: {}", exception.getMessage());
                    response.sendRedirect("/login?error=true");
                })
                .userInfoEndpoint(userInfo -> userInfo
                        .userService(customOAuth2UserService)
                )
        );

        // ── 로그아웃 ──
        http.logout((auth) -> auth
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
        );

        // CSRF 비활성화 (학습용)
        http.csrf((auth) -> auth.disable());

        // H2 콘솔은 iframe으로 렌더링되므로 같은 출처의 frame 허용
        http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }
}
