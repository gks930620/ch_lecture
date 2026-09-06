package com.ch.reservation.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 설정 — ROLE 기반 인가가 이 프로젝트의 핵심
 *
 * 관리자 화면(/admin/**)은 두 겹으로 보호한다:
 *   1) URL 보호   — 여기(SecurityConfig)에서 hasRole("ADMIN")
 *   2) 메서드 보호 — AdminController의 @PreAuthorize("hasRole('ADMIN')")
 * URL 규칙을 실수로 지워도 메서드 보호가 남아 있도록 이중 방어한다.
 *
 * @EnableMethodSecurity: @PreAuthorize 어노테이션을 동작시키는 스위치
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * 비밀번호 인코더 — BCrypt 단방향 해시 (salt 내장)
     * 회원가입 시 encode(), 로그인 시 matches()를 Security가 자동 호출
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        // ── URL별 접근 권한 (위에서부터 순서대로 매칭) ──
        http.authorizeHttpRequests((auth) -> auth
                .requestMatchers("/", "/login", "/signup", "/h2-console/**").permitAll() // 비로그인도 그리드 구경은 가능
                .requestMatchers("/error").permitAll()           // 에러 페이지 forward 경로 — 막으면 에러 대신 로그인으로 튕긴다
                .requestMatchers("/admin/**").hasRole("ADMIN")   // hasRole("ADMIN") = "ROLE_ADMIN" 권한 필요 (ROLE_ 접두사 자동)
                .anyRequest().authenticated()                    // 나머지(예약 생성, 내 예약 등)는 로그인 필수
        );

        // ── 폼 로그인 ──
        http.formLogin((auth) -> auth
                .loginPage("/login")               // 로그인 폼 페이지 (GET /login → Controller 필요)
                .loginProcessingUrl("/loginProc")  // form action URL (Security가 자동 처리 — Controller 불필요)
                .defaultSuccessUrl("/")            // 로그인 성공 후 이동
                .failureUrl("/login?error")        // 로그인 실패 후 이동
                .permitAll()
        );

        // ── 로그아웃 ──
        http.logout((auth) -> auth
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
        );

        // CSRF 비활성화 (학습용 — 운영 환경에서는 활성화 권장)
        http.csrf((auth) -> auth.disable());

        // H2 콘솔(/h2-console)은 iframe으로 렌더링되므로 같은 출처의 frame 허용
        http.headers((headers) -> headers.frameOptions((frame) -> frame.sameOrigin()));

        return http.build();
    }
}
