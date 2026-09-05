package com.shop.goods.jwt.controller;

import com.shop.goods.jwt.model.JoinDTO;
import com.shop.goods.jwt.service.JoinService;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class JoinController {

    private final JoinService joinService;

    // 회원가입.  로그인은 POST /login → JwtLoginFilter가 처리
    @PostMapping
    public ResponseEntity<?> join(@Valid @RequestBody JoinDTO joinDTO) {
        joinService.joinProcess(joinDTO);  // 중복 아이디면 ShopException(409 DUPLICATE_USERNAME)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("message", "회원가입이 완료되었습니다."));
    }
}
