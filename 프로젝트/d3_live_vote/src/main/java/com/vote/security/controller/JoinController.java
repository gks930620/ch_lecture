package com.vote.security.controller;

import com.vote.security.model.JoinDTO;
import com.vote.security.service.JoinService;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/join")
@RequiredArgsConstructor
public class JoinController {

    private final JoinService joinService;

    @PostMapping
    public ResponseEntity<?> joinPost(@Valid @RequestBody JoinDTO joinDTO) {
        joinService.joinProcess(joinDTO);  // 중복 아이디면 BusinessException(409) → GlobalExceptionHandler
        return ResponseEntity.ok(Map.of("message", "회원가입 완료!"));
    }
}
