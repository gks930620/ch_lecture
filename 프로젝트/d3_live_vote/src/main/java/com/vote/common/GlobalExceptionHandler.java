package com.vote.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 컨트롤러에서 발생한 예외를 한 곳에서 받아 {code, message} 형식으로 통일해 응답한다.
 * 컨트롤러/서비스에는 try-catch가 없어도 되고, 프론트는 항상 같은 형식만 처리하면 된다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 업무 규칙 위반 (없는 투표, 마감된 투표, 중복 투표 등)
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
        return ResponseEntity.status(e.getStatus())
            .body(new ErrorResponse(e.getCode(), e.getMessage()));
    }

    // @Valid 검증 실패 (질문이 비었거나, 보기가 2개 미만/5개 초과 등)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        // 여러 개 틀렸어도 첫 번째 메시지만 보여준다 (입문용 단순화)
        String message = e.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(err -> err.getDefaultMessage())
            .orElse("입력값이 올바르지 않습니다.");
        return ResponseEntity.badRequest()
            .body(new ErrorResponse("VALIDATION_ERROR", message));
    }

    // body가 JSON이 아니거나 형식이 깨졌을 때
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest()
            .body(new ErrorResponse("INVALID_JSON", "요청 본문(JSON) 형식이 올바르지 않습니다."));
    }

    // 그 외 예상 못한 예외 → 500 (내부 메시지는 노출하지 않는다)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnknown(Exception e) {
        e.printStackTrace();  // 서버 로그로만 확인
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("SERVER_ERROR", "서버 오류가 발생했습니다."));
    }
}
