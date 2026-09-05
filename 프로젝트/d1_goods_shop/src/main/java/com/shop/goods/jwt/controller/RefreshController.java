package com.shop.goods.jwt.controller;

import com.shop.goods.common.ErrorResponse;
import com.shop.goods.jwt.JwtUtil;
import com.shop.goods.jwt.service.RefreshService;
import com.shop.goods.jwt.util.CookieUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Access Token 만료 시 Refresh Token으로 새 토큰을 발급받는 API.
 * 프론트 fetch 래퍼(api.js)가 401 {code: TOKEN_EXPIRED}를 받으면 이 API를 호출한 뒤 원래 요청을 재시도한다.
 */
@RestController
@RequestMapping("/api/tokens")
@RequiredArgsConstructor
public class RefreshController {

    private final JwtUtil jwtUtil;
    private final RefreshService refreshService;

    @Value("${app.cookie.secure:false}")
    private boolean secureCookie;

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshAccessToken(HttpServletRequest request,
        HttpServletResponse response) {

        // Refresh Token은 httpOnly 쿠키에 있다 (로그인 때 넣어줬음)
        String token = CookieUtil.getCookieValue(request, "refresh_token");
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of("TOKEN_REQUIRED", "Refresh Token이 없습니다."));
        }

        // 폐기된 토큰(로그아웃 등)인지 검증 = DB에 있냐 없냐
        // (클라이언트가 폐기된 토큰을 사용할 수도 있고, 탈취됐을 수도 있다)
        if (!refreshService.existsByToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of("TOKEN_DISCARDED", "폐기된 Refresh Token입니다. 다시 로그인해 주세요."));
        }

        // Refresh Token 만료 검증 (삭제 전에 먼저 검증)
        if (!jwtUtil.validateToken(token)) {
            refreshService.deleteRefresh(token);  // 만료된 토큰도 DB에서 정리
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of("TOKEN_EXPIRED", "Refresh Token이 만료되었습니다. 다시 로그인해 주세요."));
        }

        // 기존 refresh 토큰 삭제 후 새로 발급 (Rotation — 한 번 쓴 Refresh Token은 재사용 불가)
        refreshService.deleteRefresh(token);

        String username = jwtUtil.extractUsername(token);
        String newAccessToken = jwtUtil.createAccessToken(username);
        String newRefreshToken = jwtUtil.createRefreshToken(username);

        refreshService.saveRefresh(newRefreshToken);

        // 새 토큰들을 다시 httpOnly 쿠키로
        CookieUtil.addTokenCookie(response, "access_token", newAccessToken, secureCookie);
        CookieUtil.addTokenCookie(response, "refresh_token", newRefreshToken, secureCookie);

        return ResponseEntity.ok(Map.of("message", "토큰이 재발급되었습니다."));
    }
}
