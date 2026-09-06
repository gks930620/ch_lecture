package com.daily.photo.jwt.filter;

import com.daily.photo.jwt.JwtUtil;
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

//Access Token을 검증하고 CustomUserAccount(UserDetails)를 SecurityContext에 저장하는 필터.
//spring_csr_jwt_access_refresh 강의 코드 그대로.
@RequiredArgsConstructor
public class JwtAccessTokenCheckAndSaveUserInfoFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;  //CustomUserDetailsService

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
        FilterChain chain)
        throws ServletException, IOException {

        String token = getTokenFromRequest(request);
        //access든 refresh든 Authorization 헤더로 보낸다고 가정.

        if (token == null) {
            chain.doFilter(request, response);
            return;
        }

        //token은 access 아니면 refresh 2개뿐
        String tokenType = jwtUtil.getTokenType(token);
        if ("refresh".equals(tokenType)) {  // NPE 방지: tokenType이 null일 수 있음 (변조된 토큰 등)
            chain.doFilter(request, response);   //refresh 토큰 → /api/refresh/reissue는 인증 필요 없는 곳이라 무사통과
            return;
        }

        //access token에 대해서...
        if (!jwtUtil.validateToken(token)) { //토큰에 문제가 있다면.. 보통은 만료.
            //※ 단순화: 변조된(서명이 다른) 토큰도 이 경로로 와 TOKEN_EXPIRED로 응답된다 — 구분하려면 JwtException 종류별(ExpiredJwtException 등) 처리가 필요
            request.setAttribute("ERROR_CAUSE", "토큰만료");
            chain.doFilter(request, response);   //인증 필요한 URL이면 SecurityConfig의 entryPoint가 401 응답
            return;
        }

        //만료 안 되었다면 SecurityContext에 인증정보를 담아 로그인한 것으로 판단!!
        String username = jwtUtil.extractUsername(token);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        UsernamePasswordAuthenticationToken authenticationToken =
            new UsernamePasswordAuthenticationToken(userDetails, null,
                userDetails.getAuthorities());
        authenticationToken.setDetails(
            new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        chain.doFilter(request, response);  //인증된 상태로 통과!
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {  //띄어쓰기 주의
            return bearerToken.substring(7);
        }
        return null;
    }
}
