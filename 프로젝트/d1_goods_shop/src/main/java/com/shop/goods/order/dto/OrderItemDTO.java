package com.shop.goods.order.dto;

import com.shop.goods.order.OrderItemEntity;
import lombok.Getter;

@Getter
public class OrderItemDTO {

    private final String productName;
    private final int price;
    private final int quantity;
    private final int totalPrice;

    private OrderItemDTO(String productName, int price, int quantity) {
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.totalPrice = price * quantity;
    }

    public static OrderItemDTO from(OrderItemEntity entity) {
        return new OrderItemDTO(entity.getProductName(), entity.getPrice(), entity.getQuantity());
    }
}
