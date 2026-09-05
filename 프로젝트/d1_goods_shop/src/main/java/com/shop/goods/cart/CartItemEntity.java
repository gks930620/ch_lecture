package com.shop.goods.cart;

import com.shop.goods.jwt.entity.UserEntity;
import com.shop.goods.product.ProductEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 장바구니 항목. 서버(DB)에 저장하므로 다른 브라우저/기기에서 로그인해도 유지된다.
 * (구간 B-1에서 localStorage에 담았던 장바구니의 "진짜" 버전)
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "cart_items",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
    // 같은 회원+같은 상품 장바구니 행은 1개만 (같은 상품을 또 담으면 수량만 +)
public class CartItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity userEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private ProductEntity productEntity;

    @Column(nullable = false)
    private int quantity;
}
