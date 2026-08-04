package com.security.jwt.controller;

import com.security.jwt.model.JoinDTO;
import com.security.jwt.service.JoinService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/api/join")
@RequiredArgsConstructor
public class JoinController {

    private  final JoinService joinService;

    @ResponseBody
    @PostMapping
    public ResponseEntity<?> joinPost(@RequestBody JoinDTO joinDTO){ //클라이언트가 body로 보낸다고 가정.
        boolean joined = joinService.joinProcess(joinDTO);
        if (!joined) {   //중복 아이디인데 성공이라고 응답하면 안 된다. 다른 에러 응답과 같은 형식으로.
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                Map.of("error", "이미 있는 ID입니다."));
        }
        return ResponseEntity.ok("회원가입 완료!");
    }
}
