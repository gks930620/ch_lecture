package com.security.jwt.filter;

import com.security.jwt.JwtUtil;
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

@RequiredArgsConstructor
public class JwtAccessTokenCheckAndSaveUserInfoFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;  //단순히  jwt기능제공
    private final UserDetailsService userDetailsService;  //내가만들고 빈 등록한 CustomUserDetailsService

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
        FilterChain chain)
        throws ServletException, IOException {

        String token = getTokenFromRequest(request);

        if (token == null) {
            chain.doFilter(request, response);
            return;
        }

        //token은 access 아니면 refresh 2개뿐
        String tokenType = jwtUtil.getTokenType(token);
        if ("refresh".equals(tokenType)) {  // NPE 방지: tokenType이 null일 수 있음 (변조된 토큰 등)
            chain.doFilter(request, response);   //refresh토큰이 있다 => /api/refresh/reissue는 인증 필요없는 곳 무사통과
            return;
        }


        //access token에 대해서....
        if (!jwtUtil.validateToken(token)) { //만료됐거나, 위조·훼손된 토큰
            //만료된 토큰은 종류(access)를 읽을 수 있지만, 위조되거나 깨진 토큰은 읽을 수 없어 null이다.
            request.setAttribute("ERROR_CAUSE", tokenType == null ? "토큰무효" : "토큰만료");
            chain.doFilter(request, response);   // access_token이 만료된거라면 인증필요한 url => security가 authenticationException
            return;
        }

        //만료 안 되었다면 SecurityContext에 인증정보 담아 로그인한걸로 판단!!
        String username = jwtUtil.extractUsername(token);
        UserDetails userDetails; //내가 만든 CustomUserAccount
        try {
            userDetails = userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            //토큰은 유효하지만 그 사이 탈퇴 등으로 사용자가 없어진 경우. 잡지 않으면 500이 되므로, 인증하지 않은 상태로 통과시킨다.
            chain.doFilter(request, response);
            return;
        }
        UsernamePasswordAuthenticationToken authenticationToken =
            new UsernamePasswordAuthenticationToken(userDetails, null,
                userDetails.getAuthorities());
        authenticationToken.setDetails(
            new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);  //이걸 해야 비로소 securityConfig가 로그인한 걸로 간주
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