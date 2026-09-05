package com.vote.security.config;

import com.vote.security.JwtUtil;
import com.vote.security.filter.JwtAccessTokenCheckAndSaveUserInfoFilter;
import com.vote.security.filter.JwtLoginFilter;
import com.vote.security.service.CustomUserDetailsService;
import com.vote.security.service.RefreshService;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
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
    private final AuthenticationConfiguration authenticationConfiguration;  // authenticationManager를 갖고 있는 빈
    private final RefreshService refreshService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http  // 내부 H2 콘솔 확인용 (개발 편의)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/h2-console/**").permitAll()
            )
            .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        http  // 기본 session 방식 관련 전부 X (JWT는 무상태)
            .csrf(csrf -> csrf.disable())
            .sessionManagement(
                session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(form -> form.disable())
            .logout(logout -> logout.disable())
            .httpBasic(basic -> basic.disable());

        http  // 경로별 인증/인가 설정
            .authorizeHttpRequests(auth -> auth
                // 컨트롤러 예외(500 등)로 /error 포워드 시 ERROR 디스패치엔 JWT필터(OncePerRequest)가 재실행되지 않아
                // SecurityContext가 비어있다. anyRequest().authenticated()가 이를 401로 가리지 않도록 ERROR 디스패치는 허용.
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                // 정적 프론트 파일 (순수 HTML+JS)
                .requestMatchers("/", "/*.html", "/css/**", "/js/**", "/favicon.ico").permitAll()

                // 로그인/회원가입/재발급
                .requestMatchers("/login", "/api/join", "/api/refresh/reissue").permitAll()

                // WebSocket 핸드셰이크 — 결과 화면은 비로그인도 봐야 하므로 연결 자체를 허용.
                // (채팅 강의에선 CONNECT 때 JWT를 검사했지만, 여기선 "공개 구독"이라 검사하지 않는다)
                .requestMatchers("/ws-vote/**").permitAll()

                // 투표 조회(공유 링크)와 참여는 비로그인 허용
                .requestMatchers(HttpMethod.GET, "/api/votes/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/votes/*/ballots").permitAll()

                // 투표 만들기·마감·내 목록·로그아웃은 로그인 필요
                .requestMatchers(HttpMethod.POST, "/api/votes").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/votes/*/close").authenticated()
                .requestMatchers("/api/my/**", "/api/logout").authenticated()

                // Security 6는 매칭되는 규칙이 없으면 거부한다. 기본값을 눈에 보이게 명시.
                .anyRequest().authenticated()
            );

        http  // 필터
            .userDetailsService(customUserDetailsService)
            .addFilterAt(
                new JwtLoginFilter(authenticationConfiguration.getAuthenticationManager(), jwtUtil,
                    refreshService),
                UsernamePasswordAuthenticationFilter.class)  // 기존 세션 방식의 로그인 검증 필터 대체
            .addFilterBefore(
                new JwtAccessTokenCheckAndSaveUserInfoFilter(jwtUtil, customUserDetailsService),
                UsernamePasswordAuthenticationFilter.class);

        http  // 인증 실패 응답도 {code, message} 형식으로 통일
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    String errorCause =
                        request.getAttribute("ERROR_CAUSE") != null
                            ? (String) request.getAttribute("ERROR_CAUSE") : null;

                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");

                    // JwtAccessTokenCheckAndSaveUserInfoFilter에서 만료 표시한 경우
                    if ("토큰만료".equals(errorCause)) {
                        // 프론트는 이 code를 보고 /api/refresh/reissue로 재발급을 시도한다
                        response.getWriter()
                            .write("{\"code\": \"TOKEN_EXPIRED\", \"message\": \"Access Token이 만료되었습니다.\"}");
                        return;
                    }
                    // 토큰 없이(비로그인) 인증 필요한 곳에 접근했을 때
                    response.getWriter()
                        .write("{\"code\": \"UNAUTHORIZED\", \"message\": \"로그인이 필요합니다.\"}");
                    // 로그인 실패(아이디/비번 틀림)는 JwtLoginFilter가 직접 401 JSON으로 응답하므로 여기로 오지 않는다.
                })
            );
        return http.build();
    }
}
