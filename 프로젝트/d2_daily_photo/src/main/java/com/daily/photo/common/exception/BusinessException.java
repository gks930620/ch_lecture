package com.daily.photo.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 비즈니스 규칙 위반(하루 1장 초과, 남의 댓글 삭제 시도 등)을 표현하는 예외.
 * 서비스에서 던지면 GlobalExceptionHandler 가 받아 {code, message} 형태로 응답한다.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;  // 응답 HTTP 상태코드
    private final String code;        // 에러 응답의 code 필드

    public BusinessException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }
}
