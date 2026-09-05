package com.shop.goods.cart.dto;

import com.shop.goods.cart.CartItemEntity;
import lombok.Getter;

@Getter
public class CartItemDTO {

    private final Long id;          // 장바구니 항목 id (수량 변경/삭제에 사용)
    private final Long productId;
    private final String productName;
    private final int price;        // 상품 1개 가격
    private final int quantity;
    private final int totalPrice;   // price * quantity
    private final int stock;        // 현재 재고 (프론트에서 "재고보다 많이 담김" 표시용)

    private CartItemDTO(Long id, Long productId, String productName, int price, int quantity,
        int stock) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.totalPrice = price * quantity;
        this.stock = stock;
    }

    public static CartItemDTO from(CartItemEntity entity) {
        return new CartItemDTO(
            entity.getId(),
            entity.getProductEntity().getId(),
            entity.getProductEntity().getName(),
            entity.getProductEntity().getPrice(),
            entity.getQuantity(),
            entity.getProductEntity().getStock()
        );
    }
}
