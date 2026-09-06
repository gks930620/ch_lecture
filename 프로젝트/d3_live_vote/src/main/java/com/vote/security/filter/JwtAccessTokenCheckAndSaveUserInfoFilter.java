package com.vote.security.filter;

import com.vote.security.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

// Access Token을 검증하고 CustomUserAccount(UserDetails)를 SecurityContext에 저장하는 필터
// (spring_csr_jwt_access_refresh 강의와 같은 구조)
@RequiredArgsConstructor
public class JwtAccessTokenCheckAndSaveUserInfoFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
        FilterChain chain) throws ServletException, IOException {

        String token = getTokenFromRequest(request);
        // access든 refresh든 Authorization 헤더로 온다고 가정

        if (token == null) {
            // 토큰이 없어도 일단 통과 — 비로그인 참여 API처럼 permitAll인 곳이 많다.
            // 인증이 필요한 URL이면 뒤에서 Security가 401 처리한다.
            chain.doFilter(request, response);
            return;
        }

        String tokenType = jwtUtil.getTokenType(token);
        if ("refresh".equals(tokenType)) {  // refresh 토큰은 /api/refresh/reissue(permitAll)용 → 그냥 통과
            chain.doFilter(request, response);
            return;
        }

        if (!jwtUtil.validateToken(token)) {  // 코드에 문제가 없다면 보통 만료됐을 때
            // ※ 단순화: 변조된(서명이 다른) 토큰도 이 경로로 와 TOKEN_EXPIRED로 응답된다 — 구분하려면 JwtException 종류별(ExpiredJwtException 등) 처리가 필요
            request.setAttribute("ERROR_CAUSE", "토큰만료");
            chain.doFilter(request, response);  // 인증 필요한 URL이면 entryPoint에서 401 응답
            return;
        }

        // 유효한 access 토큰 → SecurityContext에 인증 정보 저장 = 로그인한 것으로 판단
        String username = jwtUtil.extractUsername(token);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        UsernamePasswordAuthenticationToken authenticationToken =
            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        chain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
