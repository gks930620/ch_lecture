package com.shop.goods.product;

import com.shop.goods.product.dto.ProductDTO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 상품 조회 API. 로그인 없이 누구나 조회 가능 (SecurityConfig에서 GET permitAll)
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // 상품 목록
    @GetMapping
    public ResponseEntity<List<ProductDTO>> list() {
        return ResponseEntity.ok(productService.findAll());
    }

    // 상품 상세
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> detail(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }
}
