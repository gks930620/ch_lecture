package com.shop.goods.jwt.controller;

import com.shop.goods.jwt.model.CustomUserAccount;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    // 현재 로그인한 사용자 정보. 프론트가 헤더(로그인 상태, 관리자 메뉴 표시)에 사용한다.
    // 비로그인이면 SecurityConfig가 401 {code: UNAUTHORIZED} 응답.
    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal CustomUserAccount customUserAccount) {
        return ResponseEntity.ok(Map.of(
            "username", customUserAccount.getUsername(),
            "roles", customUserAccount.getRoles()
        ));
    }
}
