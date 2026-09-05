package com.shop.goods.product.dto;

import com.shop.goods.product.ProductEntity;
import lombok.Getter;

/**
 * 상품 응답 DTO. Entity를 그대로 응답하지 않고 DTO로 변환해서 내려준다.
 * (Entity를 그대로 노출하면 나중에 컬럼 하나 바꿀 때 API 계약까지 같이 깨진다)
 */
@Getter
public class ProductDTO {

    private final Long id;
    private final String name;
    private final int price;
    private final int stock;
    private final String description;

    private ProductDTO(Long id, String name, int price, int stock, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.description = description;
    }

    public static ProductDTO from(ProductEntity entity) {
        return new ProductDTO(entity.getId(), entity.getName(), entity.getPrice(),
            entity.getStock(), entity.getDescription());
    }
}
