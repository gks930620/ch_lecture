package com.daily.photo.jwt.config;

import com.daily.photo.jwt.JwtUtil;
import com.daily.photo.jwt.filter.JwtAccessTokenCheckAndSaveUserInfoFilter;
import com.daily.photo.jwt.filter.JwtLoginFilter;
import com.daily.photo.jwt.service.CustomUserDetailsService;
import com.daily.photo.jwt.service.RefreshService;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

//spring_csr_jwt_access_refresh 강의의 SecurityConfig 구조 그대로.
//바뀐 것: 이 프로젝트의 화면(html/css/js)·시드 이미지·업로드 사진 경로를 permitAll에 추가.
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService customUserDetailsService;
    private final AuthenticationConfiguration authenticationConfiguration;  //authenticationManager를 갖고 있는 빈.
    private final RefreshService refreshService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http  //내부 H2 콘솔 확인용.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/h2-console/**").permitAll()
            )
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        http    //기본 session 방식 관련 다 X
            .csrf(csrf -> csrf.disable())
            .sessionManagement(
                session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(form -> form.disable())
            .logout(logout -> logout.disable())
            .httpBasic(basic -> basic.disable());

        http   //경로와 인증/인가 설정.
            .authorizeHttpRequests(auth -> auth
                // 컨트롤러 예외(500 등)로 /error 포워드 시 ERROR 디스패치엔 JWT필터(OncePerRequest)가 재실행되지 않아
                // SecurityContext가 비어있다. anyRequest().authenticated()가 이를 401로 가리지 않도록 ERROR 디스패치는 허용.
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                // 화면(정적 파일)은 누구나 접근 가능 — 로그인 여부 판단은 프론트 JS가 한다.
                // 이미지는 <img src>로 요청돼 Authorization 헤더를 붙일 수 없으므로 반드시 permitAll이어야 한다.
                .requestMatchers("/", "/*.html", "/favicon.ico",
                    "/css/**", "/js/**", "/images/**", "/uploads/**").permitAll()
                .requestMatchers("/login", "/api/join", "/api/refresh/reissue").permitAll() //login필터는 기본적으로 /login일 때 동작
                // 그 밖의 API(사진 업로드/피드/좋아요/댓글/내 정보)는 전부 로그인(Access Token) 필요.
                // Security 6는 매칭되는 규칙이 없으면 거부하지만, 기본값을 눈에 보이게 명시해 의도를 드러낸다.
                .anyRequest().authenticated()
            );

        http          //필터
            .userDetailsService(customUserDetailsService)
            .addFilterAt(
                new JwtLoginFilter(authenticationConfiguration.getAuthenticationManager(), jwtUtil,
                    refreshService),
                UsernamePasswordAuthenticationFilter.class)  //기존 세션방식의 로그인 검증필터 대체.
            .addFilterBefore(
                new JwtAccessTokenCheckAndSaveUserInfoFilter(jwtUtil, customUserDetailsService),
                UsernamePasswordAuthenticationFilter.class);

        http
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    String errorCause =
                        request.getAttribute("ERROR_CAUSE") != null ? (String) request.getAttribute(
                            "ERROR_CAUSE") : null;
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    // Access Token 만료 → 프론트가 이 code를 보고 Refresh 재발급을 시도한다.
                    if ("토큰만료".equals(errorCause)) {
                        response.getWriter().write(
                            "{\"code\": \"TOKEN_EXPIRED\", \"message\": \"Access Token이 만료되었습니다.\"}");
                        return;
                    }
                    // 토큰 없이 인증 필요한 곳에 접근했을 때.
                    response.getWriter().write(
                        "{\"code\": \"UNAUTHORIZED\", \"message\": \"로그인이 필요합니다.\"}");
                    // 로그인 실패(아이디/비번 틀림)는 JwtLoginFilter가 직접 401 JSON으로 응답하므로 여기로 오지 않는다.
                })
            );
        return http.build();
    }
}
