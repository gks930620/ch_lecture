package com.shop.goods.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 에러 응답 통일 형식: { "code": "...", "message": "..." }
 *
 * 프론트는 어떤 API가 실패하든 항상 이 두 필드만 보고 처리하면 된다.
 * (프론트와 백엔드의 에러 형식이 어긋나면 alert가 엉망이 된다 — 그래서 형식을 하나로 통일한다)
 */
@Getter
@AllArgsConstructor
public class ErrorResponse {
    private final String code;     // 에러 코드 (예: OUT_OF_STOCK, TOKEN_EXPIRED)
    private final String message;  // 사람이 읽는 메시지

    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(code, message);
    }
}
