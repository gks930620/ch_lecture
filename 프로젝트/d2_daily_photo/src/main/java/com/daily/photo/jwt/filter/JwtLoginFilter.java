package com.daily.photo.jwt.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.daily.photo.jwt.JwtUtil;
import com.daily.photo.jwt.model.CustomUserAccount;
import com.daily.photo.jwt.service.RefreshService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

//username, password를 이용해 로그인 판단을 하는 필터. /login URL일 때 동작.
//spring_csr_jwt_access_refresh 강의 코드 그대로 (에러 응답만 {code, message} 형식으로 통일).
@RequiredArgsConstructor
public class JwtLoginFilter extends UsernamePasswordAuthenticationFilter {

    private final AuthenticationManager authenticationManager;  //new로 생성하면 부모의 필드가 null이라 생성자로 주입.
    private final JwtUtil jwtUtil;
    private final RefreshService refreshService;

    // 로그인 시도
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        try {
            // JWT 방식(API 서버 분리)에서는 username, password가 body(JSON)에 담겨 온다.
            // 기본 UsernamePasswordAuthenticationFilter는 파라미터를 처리하므로 재정의.
            Map<String, String> credentials = new ObjectMapper().readValue(request.getInputStream(), HashMap.class);
            String username = credentials.get("username");
            String password = credentials.get("password");

            UsernamePasswordAuthenticationToken authRequest = UsernamePasswordAuthenticationToken.unauthenticated(username, password);
            this.setDetails(request, authRequest);
            return authenticationManager.authenticate(authRequest);  //여기서 AuthenticationException 발생 가능.
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse authentication request", e);  //readValue 과정에서 발생.
        }
    }

    // 로그인 성공 → JWT 토큰 발급 (JSON body로 반환 — 프론트는 localStorage에 보관)
    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException, ServletException {
        CustomUserAccount customUserAccount = (CustomUserAccount) authResult.getPrincipal();

        String accessToken = jwtUtil.createAccessToken(customUserAccount.getUsername());
        String refreshToken = jwtUtil.createRefreshToken(customUserAccount.getUsername());

        // 새 Refresh Token 저장 (재발급 시 DB에 있는지 검증하기 위해)
        refreshService.saveRefresh(refreshToken);

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(new ObjectMapper().writeValueAsString(
            Map.of("access_token", accessToken, "refresh_token", refreshToken)
        ));
    }

    // 로그인 실패 → 필터가 직접 401 + JSON 응답 (다른 에러 응답과 같은 {code, message} 형식)
    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request,
        HttpServletResponse response, AuthenticationException failed)
        throws IOException, ServletException {
        SecurityContextHolder.clearContext();
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);  //로그인 실패도 401로 하는 게 보통
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
            "{\"code\": \"LOGIN_FAILED\", \"message\": \"아이디 또는 비밀번호가 올바르지 않습니다.\"}");
    }
}
