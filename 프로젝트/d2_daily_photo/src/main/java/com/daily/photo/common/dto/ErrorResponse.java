package com.daily.photo.common.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 모든 에러 응답을 {code, message} 한 가지 형태로 통일한다.
 * 프론트는 어떤 API가 실패하든 error.message 만 꺼내 보여주면 된다.
 * (형식이 API마다 다르면 프론트의 에러 처리 코드가 지저분해진다 — D-1 스펙의 "에러 응답 규격화"와 같은 이유)
 */
@Getter
@AllArgsConstructor
public class ErrorResponse {
    private String code;     // 에러 구분용 코드 (예: DAILY_LIMIT, FORBIDDEN, UNAUTHORIZED)
    private String message;  // 사용자에게 보여줄 메시지

    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(code, message);
    }
}
