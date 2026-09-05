package com.example.market.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * 전역 예외 처리
 *
 * Service에서 던지는 IllegalArgumentException(잘못된 요청),
 * IllegalStateException(권한 없음 등)을 받아 간단한 에러 페이지를 보여준다.
 * 없으면 사용자가 Whitelabel Error Page(500)를 보게 된다.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public String handleBadRequest(RuntimeException e, Model model) {
        log.warn("요청 처리 실패: {}", e.getMessage());
        model.addAttribute("message", e.getMessage());
        return "error/message";
    }
}
