package com.daily.photo.jwt.controller;

import com.daily.photo.common.dto.ErrorResponse;
import com.daily.photo.jwt.JwtUtil;
import com.daily.photo.jwt.service.RefreshService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//spring_csr_jwt_access_refresh 강의의 재발급 방식 그대로 (Rotation 포함).
@RestController
@RequestMapping("/api/refresh")
@RequiredArgsConstructor
public class RefreshController {

    private final JwtUtil jwtUtil;
    private final RefreshService refreshService;

    @PostMapping("/reissue")
    public ResponseEntity<?> refreshAccessToken(
        @RequestHeader(value = "Authorization", required = false) String refreshToken) {
        //refresh 토큰도 Authorization 헤더로 보낸다 (필터의 토큰 추출과 동일한 방식)
        if (refreshToken == null || !refreshToken.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of("REFRESH_REQUIRED", "Refresh Token이 필요합니다."));
        }
        String token = refreshToken.substring(7);

        //폐기된 토큰(로그아웃)인지도 검증 = DB에 있냐 없냐! (클라이언트가 폐기된 토큰을 쓸 수도, 탈취됐을 수도)
        if (!refreshService.existsByToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of("REFRESH_DISCARDED", "폐기된 Refresh Token입니다."));
        }

        // Refresh Token 만료 검증 (삭제 전에 먼저 검증)
        if (!jwtUtil.validateToken(token)) {
            refreshService.deleteRefresh(token);  //만료된 토큰도 DB에서 정리
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of("REFRESH_EXPIRED", "Refresh Token이 만료되었습니다. 다시 로그인해주세요."));
        }

        //기존 refresh 토큰 삭제 (Rotation — 한 번 쓴 refresh는 재사용 못 하게)
        refreshService.deleteRefresh(token);

        String username = jwtUtil.extractUsername(token);

        String newAccessToken = jwtUtil.createAccessToken(username);
        String newRefreshToken = jwtUtil.createRefreshToken(username);

        refreshService.saveRefresh(newRefreshToken);  //새 refresh 토큰은 저장
        return ResponseEntity.ok(
            Map.of("access_token", newAccessToken, "refresh_token", newRefreshToken));
    }
}
