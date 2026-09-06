package com.shop.goods.jwt.filter;

import com.shop.goods.jwt.JwtUtil;
import com.shop.goods.jwt.util.CookieUtil;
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
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 매 요청마다 Access Token을 검증하고, 유효하면 사용자 정보를 SecurityContext에 저장하는 필터.
 * (보통 JwtAuthorizationFilter라는 이름을 쓰기도 한다 — 강의 프로젝트와 같은 이름 유지)
 */
@RequiredArgsConstructor
public class JwtAccessTokenCheckAndSaveUserInfoFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;  // CustomUserDetailsService

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
        FilterChain chain) throws ServletException, IOException {

        String token = getTokenFromRequest(request);

        if (token == null) {  // 토큰이 아예 없다 → 비로그인. 보호된 URL이면 SecurityConfig가 401 처리
            chain.doFilter(request, response);
            return;
        }

        // 토큰은 access 아니면 refresh 2가지뿐
        String tokenType = jwtUtil.getTokenType(token);
        if ("refresh".equals(tokenType)) {
            // refresh 토큰은 여기서 인증 처리하지 않는다 → /api/tokens/refresh(permitAll)로 통과만 시킨다
            chain.doFilter(request, response);
            return;
        }

        if (!jwtUtil.validateToken(token)) {
            // 코드에 문제가 없다면 보통 만료됐을 때. 프론트가 재발급을 시도할 수 있도록 원인을 남긴다
            // ※ 단순화: 변조된(서명이 다른) 토큰도 이 경로로 와 TOKEN_EXPIRED로 응답된다 — 구분하려면 JwtException 종류별(ExpiredJwtException 등) 처리가 필요
            request.setAttribute("ERROR_CAUSE", "TOKEN_EXPIRED");
            chain.doFilter(request, response);
            return;
        }

        // 유효한 Access Token → SecurityContext에 인증 정보를 담아 "로그인한 상태"로 만든다
        try {
            String username = jwtUtil.extractUsername(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(userDetails, null,
                    userDetails.getAuthorities());
            authenticationToken.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        } catch (UsernameNotFoundException e) {
            // 토큰은 유효한데 회원이 삭제된 경우 등 → 쿠키를 지우고 비로그인으로 통과
            CookieUtil.expireCookie(response, "access_token");
            CookieUtil.expireCookie(response, "refresh_token");
        }
        chain.doFilter(request, response);
    }

    // Authorization 헤더(Bearer) 우선, 없으면 access_token 쿠키에서 꺼낸다
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) { // 띄어쓰기 주의
            return bearerToken.substring(7);
        }
        return CookieUtil.getCookieValue(request, "access_token");
    }
}
