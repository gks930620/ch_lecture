package com.shop.goods.jwt.filter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.goods.jwt.JwtUtil;
import com.shop.goods.jwt.model.CustomUserAccount;
import com.shop.goods.jwt.service.RefreshService;
import com.shop.goods.jwt.util.CookieUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * username, password로 로그인 판단을 하는 필터. POST /login 일 때 동작.
 * 성공하면 Access/Refresh 토큰을 만들어 httpOnly 쿠키로 내려준다. (spring_csr_final 강의의 웹 방식)
 */
public class JwtLoginFilter extends UsernamePasswordAuthenticationFilter {

    private final AuthenticationManager authenticationManager;  // new로 생성하면 부모의 필드가 null이라 생성자로 주입
    private final JwtUtil jwtUtil;
    private final RefreshService refreshService;
    private final boolean secureCookie;

    public JwtLoginFilter(AuthenticationManager authenticationManager, JwtUtil jwtUtil,
        RefreshService refreshService, boolean secureCookie) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.refreshService = refreshService;
        this.secureCookie = secureCookie;
    }

    // 로그인 시도
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request,
        HttpServletResponse response) throws AuthenticationException {
        try {
            // API 방식 로그인은 username/password가 파라미터가 아니라 JSON body에 담겨 온다.
            // (기본 UsernamePasswordAuthenticationFilter는 파라미터만 처리해서 이 부분을 재정의)
            Map<String, String> credentials = new ObjectMapper()
                .readValue(request.getInputStream(), new TypeReference<Map<String, String>>() {});
            String username = credentials.get("username");
            String password = credentials.get("password");

            UsernamePasswordAuthenticationToken authRequest =
                UsernamePasswordAuthenticationToken.unauthenticated(username, password);
            this.setDetails(request, authRequest);
            // 결국 username/password를 CustomUserDetailsService의 return값(CustomUserAccount)과 비교한다
            return authenticationManager.authenticate(authRequest); // 틀리면 AuthenticationException
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse authentication request", e);
        }
    }

    // 로그인 성공 → JWT 발급 + httpOnly 쿠키 저장
    @Override
    protected void successfulAuthentication(HttpServletRequest request,
        HttpServletResponse response, FilterChain chain, Authentication authResult)
        throws IOException, ServletException {
        CustomUserAccount customUserAccount = (CustomUserAccount) authResult.getPrincipal();
        String username = customUserAccount.getUsername();

        String accessToken = jwtUtil.createAccessToken(username);
        String refreshToken = jwtUtil.createRefreshToken(username);

        // Refresh Token은 DB에도 저장 (로그아웃 시 폐기할 수 있도록)
        refreshService.saveRefresh(refreshToken);

        // 토큰은 httpOnly 쿠키로 → JS에서 읽을 수 없고, 이후 요청에 브라우저가 자동으로 실어 보낸다
        CookieUtil.addTokenCookie(response, "access_token", accessToken, secureCookie);
        CookieUtil.addTokenCookie(response, "refresh_token", refreshToken, secureCookie);

        // body에는 화면 표시용 정보만 내려준다 (토큰은 쿠키에만 있다)
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(new ObjectMapper().writeValueAsString(
            Map.of("username", username, "roles", customUserAccount.getRoles())
        ));
    }

    // 로그인 실패 → 필터가 직접 401 + {code, message} JSON 응답
    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request,
        HttpServletResponse response, AuthenticationException failed)
        throws IOException, ServletException {
        SecurityContextHolder.clearContext();
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 로그인 실패도 401로 하는 게 보통
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
            "{\"code\": \"LOGIN_FAILED\", \"message\": \"아이디 또는 비밀번호가 올바르지 않습니다.\"}");
    }
}
