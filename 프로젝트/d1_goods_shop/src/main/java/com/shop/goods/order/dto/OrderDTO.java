package com.shop.goods.order.dto;

import com.shop.goods.order.OrderEntity;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;

@Getter
public class OrderDTO {

    private final Long id;
    private final String orderNumber;
    private final String username;   // 관리자 주문 목록에서 누가 주문했는지 표시용
    private final int totalPrice;
    private final LocalDateTime orderedAt;
    private final List<OrderItemDTO> items;

    private OrderDTO(Long id, String orderNumber, String username, int totalPrice,
        LocalDateTime orderedAt, List<OrderItemDTO> items) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.username = username;
        this.totalPrice = totalPrice;
        this.orderedAt = orderedAt;
        this.items = items;
    }

    public static OrderDTO from(OrderEntity entity) {
        return new OrderDTO(
            entity.getId(),
            entity.getOrderNumber(),
            entity.getUserEntity().getUsername(),
            entity.getTotalPrice(),
            entity.getOrderedAt(),
            entity.getOrderItems().stream().map(OrderItemDTO::from).toList()
        );
    }
}
