package com.vote.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 모든 에러 응답의 통일 형식: { "code": "...", "message": "..." }
 * 프론트는 어떤 API가 실패하든 이 형식만 파싱하면 된다.
 * (컨트롤러 예외는 GlobalExceptionHandler가, 인증 실패는 SecurityConfig/필터가 같은 형식으로 내려준다)
 */
@Getter
@AllArgsConstructor
public class ErrorResponse {

    private final String code;
    private final String message;
}
