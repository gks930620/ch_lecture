package com.vote.security.controller;

import com.vote.common.ErrorResponse;
import com.vote.security.JwtUtil;
import com.vote.security.model.CustomUserAccount;
import com.vote.security.service.RefreshService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 로그인은 /login → JwtLoginFilter에서 처리. 여기는 로그아웃(Refresh Token 폐기)만.
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LogoutController {

    private final RefreshService refreshService;
    private final JwtUtil jwtUtil;

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("RefreshToken") String refreshToken,
        @AuthenticationPrincipal CustomUserAccount customUserAccount) {

        if (!jwtUtil.validateToken(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("REFRESH_INVALID", "유효하지 않은 Refresh Token입니다."));
        }
        // 남의 refresh 토큰을 지우지 못하도록, 토큰의 주인과 인증된 사용자가 같은지 확인
        if (!jwtUtil.extractUsername(refreshToken).equals(customUserAccount.getUsername())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse("NOT_TOKEN_OWNER", "본인의 Refresh Token이 아닙니다."));
        }

        refreshService.deleteRefresh(refreshToken);
        return ResponseEntity.ok(Map.of("message", "로그아웃 되었습니다."));
    }
}
