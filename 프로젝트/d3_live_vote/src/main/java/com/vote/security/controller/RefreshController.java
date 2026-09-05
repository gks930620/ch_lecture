package com.vote.security.controller;

import com.vote.common.ErrorResponse;
import com.vote.security.JwtUtil;
import com.vote.security.service.RefreshService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/refresh")
@RequiredArgsConstructor
public class RefreshController {

    private final JwtUtil jwtUtil;
    private final RefreshService refreshService;

    @PostMapping("/reissue")
    public ResponseEntity<?> refreshAccessToken(
        @RequestHeader(value = "Authorization", required = false) String refreshToken) {
        // Refresh 토큰도 Authorization 헤더에 담아 보낸다 (필터의 토큰 추출과 동일한 방식)
        if (refreshToken == null || !refreshToken.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("REFRESH_REQUIRED", "Refresh Token이 필요합니다."));
        }
        String token = refreshToken.substring(7);

        // 폐기된 토큰(로그아웃 등)인지 검증 = DB에 있냐 없냐
        if (!refreshService.existsByToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("REFRESH_DISCARDED", "폐기된 Refresh Token입니다."));
        }

        // 만료 검증 (삭제 전에 먼저)
        if (!jwtUtil.validateToken(token)) {
            refreshService.deleteRefresh(token);  // 만료된 토큰도 DB에서 정리
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("REFRESH_EXPIRED", "만료된 Refresh Token입니다. 다시 로그인하세요."));
        }

        // 기존 refresh 토큰 삭제 후 새로 발급 (Rotation)
        refreshService.deleteRefresh(token);

        String username = jwtUtil.extractUsername(token);
        String newAccessToken = jwtUtil.createAccessToken(username);
        String newRefreshToken = jwtUtil.createRefreshToken(username);
        refreshService.saveRefresh(newRefreshToken);

        return ResponseEntity.ok(
            Map.of("access_token", newAccessToken, "refresh_token", newRefreshToken));
    }
}
