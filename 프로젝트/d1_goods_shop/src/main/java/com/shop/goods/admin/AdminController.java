package com.shop.goods.admin;

import com.shop.goods.admin.dto.StockUpdateDTO;
import com.shop.goods.order.OrderService;
import com.shop.goods.order.dto.OrderDTO;
import com.shop.goods.product.ProductService;
import com.shop.goods.product.dto.ProductDTO;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 관리자 전용 API.
 * SecurityConfig에서 /api/admin/** 은 hasRole("ADMIN") → ROLE_ADMIN 권한이 없으면 403 {code: FORBIDDEN}.
 * (버튼을 숨기는 건 프론트의 예의일 뿐, 실제로 막는 건 항상 서버다)
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProductService productService;
    private final OrderService orderService;

    // 상품 재고 수정
    @PatchMapping("/products/{id}/stock")
    public ResponseEntity<ProductDTO> updateStock(@PathVariable Long id,
        @Valid @RequestBody StockUpdateDTO stockUpdateDTO) {
        return ResponseEntity.ok(productService.updateStock(id, stockUpdateDTO.getStock()));
    }

    // 전체 주문 조회
    @GetMapping("/orders")
    public ResponseEntity<List<OrderDTO>> allOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }
}
