package com.shop.goods.order;

import com.shop.goods.jwt.model.CustomUserAccount;
import com.shop.goods.order.dto.OrderDTO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 주문 API. 전부 로그인 필요 → 비로그인 요청은 401.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // 주문 생성 (장바구니 전체 → 주문). 성공 시 주문번호가 포함된 주문 정보 응답
    @PostMapping
    public ResponseEntity<OrderDTO> createOrder(@AuthenticationPrincipal CustomUserAccount user) {
        OrderDTO order = orderService.createOrder(user.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    // 내 주문 내역
    @GetMapping("/my")
    public ResponseEntity<List<OrderDTO>> myOrders(
        @AuthenticationPrincipal CustomUserAccount user) {
        return ResponseEntity.ok(orderService.getMyOrders(user.getUsername()));
    }
}
