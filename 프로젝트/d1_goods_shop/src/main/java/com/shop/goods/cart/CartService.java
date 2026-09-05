package com.shop.goods.cart;

import com.shop.goods.cart.dto.CartAddDTO;
import com.shop.goods.cart.dto.CartItemDTO;
import com.shop.goods.cart.repository.CartItemRepository;
import com.shop.goods.common.ShopException;
import com.shop.goods.jwt.entity.UserEntity;
import com.shop.goods.jwt.repository.UserRepository;
import com.shop.goods.product.ProductEntity;
import com.shop.goods.product.repository.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // 내 장바구니 조회
    @Transactional(readOnly = true)
    public List<CartItemDTO> getMyCart(String username) {
        UserEntity user = userRepository.findByUsername(username);
        return cartItemRepository.findByUserEntityOrderByIdAsc(user).stream()
            .map(CartItemDTO::from)
            .toList();
    }

    // 장바구니 담기. 같은 상품을 또 담으면 수량만 + (B-1 규칙과 동일)
    @Transactional
    public CartItemDTO addItem(String username, CartAddDTO cartAddDTO) {
        UserEntity user = userRepository.findByUsername(username);
        ProductEntity product = productRepository.findById(cartAddDTO.getProductId())
            .orElseThrow(() -> new ShopException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND",
                "존재하지 않는 상품입니다."));

        CartItemEntity cartItem = cartItemRepository.findByUserEntityAndProductEntity(user, product);
        int newQuantity = (cartItem == null ? 0 : cartItem.getQuantity()) + cartAddDTO.getQuantity();

        // 담는 시점에도 재고보다 많이는 못 담게 막는다 (최종 확인은 주문 시점에 다시 한다)
        if (newQuantity > product.getStock()) {
            throw new ShopException(HttpStatus.CONFLICT, "OUT_OF_STOCK",
                product.getName() + "의 재고가 부족합니다. (남은 재고: " + product.getStock() + "개)");
        }

        if (cartItem == null) {
            cartItem = new CartItemEntity();
            cartItem.setUserEntity(user);
            cartItem.setProductEntity(product);
        }
        cartItem.setQuantity(newQuantity);
        cartItemRepository.save(cartItem);
        return CartItemDTO.from(cartItem);
    }

    // 수량 변경
    @Transactional
    public CartItemDTO updateQuantity(String username, Long cartItemId, int quantity) {
        CartItemEntity cartItem = findMyCartItem(username, cartItemId);

        if (quantity > cartItem.getProductEntity().getStock()) {
            throw new ShopException(HttpStatus.CONFLICT, "OUT_OF_STOCK",
                cartItem.getProductEntity().getName() + "의 재고가 부족합니다. (남은 재고: "
                    + cartItem.getProductEntity().getStock() + "개)");
        }
        cartItem.setQuantity(quantity);
        return CartItemDTO.from(cartItem);
    }

    // 항목 삭제
    @Transactional
    public void deleteItem(String username, Long cartItemId) {
        CartItemEntity cartItem = findMyCartItem(username, cartItemId);
        cartItemRepository.delete(cartItem);
    }

    // 내 장바구니 항목인지 확인하며 조회 (남의 장바구니 항목 id를 넘겨도 못 건드리게)
    private CartItemEntity findMyCartItem(String username, Long cartItemId) {
        CartItemEntity cartItem = cartItemRepository.findById(cartItemId)
            .orElseThrow(() -> new ShopException(HttpStatus.NOT_FOUND, "CART_ITEM_NOT_FOUND",
                "장바구니에 없는 항목입니다."));
        if (!cartItem.getUserEntity().getUsername().equals(username)) {
            throw new ShopException(HttpStatus.FORBIDDEN, "FORBIDDEN", "본인의 장바구니 항목이 아닙니다.");
        }
        return cartItem;
    }
}
