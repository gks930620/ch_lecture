package com.shop.goods.jwt.controller;

import com.shop.goods.jwt.service.RefreshService;
import com.shop.goods.jwt.util.CookieUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 로그아웃: 서버에서는 Refresh Token을 DB에서 삭제(폐기)하고, 브라우저에서는 토큰 쿠키를 지운다.
 * Access Token 쿠키가 이미 만료된 상태에서도 로그아웃은 가능해야 하므로 permitAll이다.
 * (Security 기본 로그아웃 URL인 /logout은 사용하지 않는다)
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LogoutController {

    private final RefreshService refreshService;

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {

        // 쿠키의 refresh_token을 DB에서 삭제 → 이 토큰으로는 더 이상 재발급 불가
        String refreshToken = CookieUtil.getCookieValue(request, "refresh_token");
        if (refreshToken != null) {
            refreshService.deleteRefresh(refreshToken);
        }

        // 브라우저의 토큰 쿠키 삭제
        CookieUtil.expireCookie(response, "access_token");
        CookieUtil.expireCookie(response, "refresh_token");

        return ResponseEntity.ok(Map.of("message", "로그아웃되었습니다."));
    }
}
