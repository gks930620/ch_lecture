package com.shop.goods.cart.dto;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartUpdateDTO {

    @Min(value = 1, message = "수량은 1개 이상이어야 합니다.")  // 수량은 1 미만으로 내려가지 않는다 (B-1 규칙과 동일)
    private int quantity;
}
