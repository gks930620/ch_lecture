package com.security.jwt.controller;



//Login은 /login  => JwtLoginFilter에서 처리


import com.security.jwt.JwtUtil;
import com.security.jwt.model.CustomUserAccount;
import com.security.jwt.service.RefreshService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        //access 토큰을 잘못 넣었는데 성공으로 응답하면 refresh 토큰이 살아 있는 줄 모르게 되므로 종류까지 확인한다.
        if (!jwtUtil.validateToken(refreshToken) || !"refresh".equals(jwtUtil.getTokenType(refreshToken))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", "Refresh Token invalid"));
        }
        if (!jwtUtil.extractUsername(refreshToken).equals(customUserAccount.getUsername())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                Map.of("error", "본인의 Refresh Token이 아닙니다."));
        }

        refreshService.deleteRefresh(refreshToken);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

}
