package com.ch.reservation.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 전역 예외 처리
 *
 * URL을 손으로 고쳐 이상한 값을 보내면(?date=abc, startHour=abc 등)
 * 파라미터 변환 단계에서 예외가 나는데, 그대로 두면 Whitelabel Error Page가 뜬다.
 * 여기서 받아서 홈으로 돌려보내며 flash 메시지로 안내한다.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    /** 파라미터 형식 오류 — 예: 날짜/숫자 자리에 문자가 들어온 경우 */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String handleTypeMismatch(MethodArgumentTypeMismatchException e,
                                     RedirectAttributes redirectAttributes) {
        log.warn("파라미터 형식 오류: {}={}", e.getName(), e.getValue());
        redirectAttributes.addFlashAttribute("error", "요청 값의 형식이 올바르지 않습니다.");
        return "redirect:/";
    }
}
