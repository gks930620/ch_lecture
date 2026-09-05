package com.vote.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 서비스 계층에서 던지는 업무 규칙 위반 예외.
 * (예: 없는 투표, 이미 마감된 투표, 중복 투표, 내 투표가 아님 ...)
 * GlobalExceptionHandler가 받아서 {code, message} 형식으로 응답한다.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public BusinessException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }
}
