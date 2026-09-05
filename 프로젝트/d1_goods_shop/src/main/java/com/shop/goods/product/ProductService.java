package com.shop.goods.product;

import com.shop.goods.common.ShopException;
import com.shop.goods.product.dto.ProductDTO;
import com.shop.goods.product.repository.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<ProductDTO> findAll() {
        return productRepository.findAll().stream()
            .map(ProductDTO::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public ProductDTO findById(Long id) {
        ProductEntity product = productRepository.findById(id)
            .orElseThrow(() -> new ShopException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND",
                "존재하지 않는 상품입니다."));
        return ProductDTO.from(product);
    }

    // 관리자: 재고 수정
    @Transactional
    public ProductDTO updateStock(Long id, int stock) {
        ProductEntity product = productRepository.findById(id)
            .orElseThrow(() -> new ShopException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND",
                "존재하지 않는 상품입니다."));
        product.setStock(stock);  // 트랜잭션 안에서 엔티티를 바꾸면 커밋 시점에 UPDATE (더티 체킹)
        return ProductDTO.from(product);
    }
}
