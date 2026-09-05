package com.shop.goods.jwt.config;

import com.shop.goods.jwt.JwtUtil;
import com.shop.goods.jwt.filter.JwtAccessTokenCheckAndSaveUserInfoFilter;
import com.shop.goods.jwt.filter.JwtLoginFilter;
import com.shop.goods.jwt.service.CustomUserDetailsService;
import com.shop.goods.jwt.service.RefreshService;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService customUserDetailsService;
    private final AuthenticationConfiguration authenticationConfiguration; // authenticationManager를 갖고 있는 빈
    private final RefreshService refreshService;

    @Value("${app.cookie.secure:false}")
    private boolean secureCookie;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http  // 내장 H2 콘솔 확인용 (개발 편의)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/h2-console/**").permitAll())
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        http  // 세션 방식 관련 기능은 전부 사용 안 함 (JWT = STATELESS)
            .csrf(csrf -> csrf.disable())
            .sessionManagement(
                session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(form -> form.disable())
            .logout(logout -> logout.disable())   // 기본 로그아웃 대신 /api/logout 컨트롤러 사용
            .httpBasic(basic -> basic.disable());

        http  // 경로별 인증/인가 설정
            .authorizeHttpRequests(auth -> auth
                // 컨트롤러 예외(500 등)로 /error 포워드 시 ERROR 디스패치엔 JWT필터(OncePerRequest)가
                // 재실행되지 않아 SecurityContext가 비어 있다. 401로 가려지지 않도록 ERROR 디스패치는 허용.
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                // 정적 프론트 (순수 HTML+JS)
                .requestMatchers("/", "/*.html", "/css/**", "/js/**", "/favicon.ico").permitAll()

                // 인증 없이 쓰는 API: 로그인, 회원가입, 토큰 재발급, 로그아웃
                .requestMatchers("/login", "/api/users", "/api/tokens/refresh", "/api/logout").permitAll()

                // 상품 목록/상세 조회는 공개
                .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/**").permitAll()

                // 관리자 전용 (ROLE_ADMIN 권한 필요)
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // 나머지 API(장바구니, 주문, 내 정보)는 로그인 필요 → 비로그인 요청은 401
                .anyRequest().authenticated()
            );

        http  // 필터 등록
            .userDetailsService(customUserDetailsService)
            .addFilterAt(
                new JwtLoginFilter(authenticationConfiguration.getAuthenticationManager(), jwtUtil,
                    refreshService, secureCookie),
                UsernamePasswordAuthenticationFilter.class)  // 기존 세션 방식의 로그인 검증 필터 대체
            .addFilterBefore(
                new JwtAccessTokenCheckAndSaveUserInfoFilter(jwtUtil, customUserDetailsService),
                UsernamePasswordAuthenticationFilter.class);

        http  // 인증/인가 실패 응답도 {code, message} 형식으로 통일
            .exceptionHandling(ex -> ex
                // 401: 인증 없이(또는 만료된 토큰으로) 보호된 API 호출
                .authenticationEntryPoint((request, response, authException) -> {
                    String errorCause = (String) request.getAttribute("ERROR_CAUSE");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    if ("TOKEN_EXPIRED".equals(errorCause)) {
                        // Access Token 만료 → 프론트 fetch 래퍼가 이 code를 보고 재발급을 시도한다
                        response.getWriter().write(
                            "{\"code\": \"TOKEN_EXPIRED\", \"message\": \"Access Token이 만료되었습니다.\"}");
                    } else {
                        response.getWriter().write(
                            "{\"code\": \"UNAUTHORIZED\", \"message\": \"로그인이 필요합니다.\"}");
                    }
                })
                // 403: 로그인은 했지만 권한이 없음 (일반 회원이 관리자 API 호출)
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(
                        "{\"code\": \"FORBIDDEN\", \"message\": \"접근 권한이 없습니다.\"}");
                })
            );

        return http.build();
    }
}
