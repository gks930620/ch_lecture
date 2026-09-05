package com.shop.goods.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 주문 상품 1줄. 상품명/가격을 스냅샷으로 복사해 둔다.
 * (나중에 상품 가격이 바뀌어도 "주문 당시 얼마에 샀는지"는 남아야 하기 때문)
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "order_items")
public class OrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private OrderEntity orderEntity;

    @Column(nullable = false)
    private Long productId;      // 참조용 상품 id

    @Column(nullable = false)
    private String productName;  // 주문 당시 상품명 (스냅샷)

    @Column(nullable = false)
    private int price;           // 주문 당시 1개 가격 (스냅샷)

    @Column(nullable = false)
    private int quantity;
}
