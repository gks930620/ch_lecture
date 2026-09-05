package com.daily.photo.jwt.controller;

import com.daily.photo.common.dto.ErrorResponse;
import com.daily.photo.jwt.model.JoinDTO;
import com.daily.photo.jwt.service.JoinService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
    public ResponseEntity<?> joinPost(@RequestBody JoinDTO joinDTO) {
        if (joinDTO.getUsername() == null || joinDTO.getUsername().isBlank()
            || joinDTO.getPassword() == null || joinDTO.getPassword().isBlank()) {
            return ResponseEntity.badRequest()
                .body(ErrorResponse.of("INVALID_INPUT", "아이디와 비밀번호를 입력해주세요."));
        }

        boolean joined = joinService.joinProcess(joinDTO);
        if (!joined) {   //중복 아이디인데 성공이라고 응답하면 안 된다. 다른 에러 응답과 같은 형식으로.
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of("DUPLICATE_USERNAME", "이미 있는 ID입니다."));
        }
        return ResponseEntity.ok(Map.of("message", "회원가입 완료!"));
    }
}
