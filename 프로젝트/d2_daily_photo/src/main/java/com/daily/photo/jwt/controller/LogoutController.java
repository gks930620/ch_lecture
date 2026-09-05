package com.daily.photo.jwt.controller;

import com.daily.photo.common.dto.ErrorResponse;
import com.daily.photo.jwt.JwtUtil;
import com.daily.photo.jwt.model.CustomUserAccount;
import com.daily.photo.jwt.service.RefreshService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//Login은 /login => JwtLoginFilter에서 처리. 로그아웃은 서버의 Refresh Token을 폐기하는 일.
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LogoutController {

    private final RefreshService refreshService;
    private final JwtUtil jwtUtil;

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("RefreshToken") String refreshToken,
        @AuthenticationPrincipal CustomUserAccount customUserAccount) {

        //남의 refresh 토큰을 지우지 못하도록, 토큰의 주인과 인증된 사용자가 같은지 확인
        if (!jwtUtil.validateToken(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of("REFRESH_INVALID", "Refresh Token이 유효하지 않습니다."));
        }
        if (!jwtUtil.extractUsername(refreshToken).equals(customUserAccount.getUsername())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.of("FORBIDDEN", "본인의 Refresh Token이 아닙니다."));
        }

        refreshService.deleteRefresh(refreshToken);
        return ResponseEntity.ok(Map.of("message", "로그아웃 되었습니다."));
    }
}
