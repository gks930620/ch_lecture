package com.shop.goods.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 서비스 곳곳에서 던지는 비즈니스 예외.
 * GlobalExceptionHandler가 받아서 {code, message} 형식으로 응답한다.
 *
 * 사용 예: throw new ShopException(HttpStatus.CONFLICT, "OUT_OF_STOCK", "재고가 부족합니다.");
 */
@Getter
public class ShopException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public ShopException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }
}
