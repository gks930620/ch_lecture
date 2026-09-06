package com.example.market.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * 전역 예외 처리
 *
 * Service에서 던지는 IllegalArgumentException(잘못된 요청),
 * IllegalStateException(권한 없음 등)을 받아 간단한 에러 페이지를 보여준다.
 * 없으면 사용자가 Whitelabel Error Page(500)를 보게 된다.
 *
 * @ResponseStatus: 에러 페이지라도 상태코드는 200이 아니라 400으로 내려줘야
 * 브라우저·크롤러·모니터링 도구가 "실패한 요청"임을 알 수 있다.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ResponseStatus(HttpStatus.BAD_REQUEST)   // 400
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public String handleBadRequest(RuntimeException e, Model model) {
        log.warn("요청 처리 실패: {}", e.getMessage());
        model.addAttribute("message", e.getMessage());
        return "error/message";
    }
}
