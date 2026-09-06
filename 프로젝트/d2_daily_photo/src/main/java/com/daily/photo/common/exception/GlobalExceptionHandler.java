package com.daily.photo.common.exception;

import com.daily.photo.common.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 컨트롤러에서 발생하는 예외를 한 곳에서 처리해 {code, message} 형태로 통일 응답.
 * 컨트롤러/서비스마다 try-catch 를 두지 않는 이유 = 에러 응답 형식이 흩어지는 것을 막기 위해.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 비즈니스 규칙 위반 (하루 1장 초과 400, 남의 댓글 삭제 403, 없는 사진 404 등)
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
        log.warn("BusinessException: {} - {}", e.getCode(), e.getMessage());
        return ResponseEntity.status(e.getStatus())
            .body(ErrorResponse.of(e.getCode(), e.getMessage()));
    }

    // body가 JSON이 아니거나 형식이 깨졌을 때
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest()
            .body(ErrorResponse.of("INVALID_JSON", "요청 본문(JSON) 형식이 올바르지 않습니다."));
    }

    // 업로드 파일이 multipart 최대 크기(application.yml)를 넘었을 때
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        log.warn("MaxUploadSizeExceededException: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
            .body(ErrorResponse.of("FILE_TOO_LARGE", "파일이 너무 큽니다. 10MB 이하로 올려주세요."));
    }

    // 예상 못 한 예외 (최후의 보루 — 그래도 형식은 같게)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception e) {
        log.error("Unexpected Exception: ", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse.of("INTERNAL_ERROR", "서버 오류가 발생했습니다."));
    }
}
