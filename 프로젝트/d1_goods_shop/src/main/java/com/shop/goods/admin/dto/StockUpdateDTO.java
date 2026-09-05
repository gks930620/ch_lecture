package com.shop.goods.admin.dto;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockUpdateDTO {

    @Min(value = 0, message = "재고는 0개 이상이어야 합니다.")
    private int stock;
}
