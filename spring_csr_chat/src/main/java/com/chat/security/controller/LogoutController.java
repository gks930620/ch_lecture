package com.chat.security.controller;



//Login은 /login  => JwtLoginFilter에서 처리


import com.chat.security.JwtUtil;
import com.chat.security.model.CustomUserAccount;
import com.chat.security.service.RefreshService;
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

    // /api/logout 은 SecurityConfig에서 .authenticated() 이므로 헤더 2개를 사용한다.
    //  - Authorization: Bearer {accessToken}  → 인증 통과용 (JwtAccessTokenCheckAndSaveUserInfoFilter)
    //  - RefreshToken: {refreshToken}          → 실제로 폐기(삭제)할 대상
    // reissue(/api/refresh/reissue)는 permitAll 이라 Authorization에 refresh를 넣어도 되지만,
    // logout은 authenticated 라 access로 인증하고 refresh는 별도 헤더로 받아야 정상 동작한다.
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
