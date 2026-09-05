package com.shop.goods.cart;

import com.shop.goods.cart.dto.CartAddDTO;
import com.shop.goods.cart.dto.CartItemDTO;
import com.shop.goods.cart.dto.CartUpdateDTO;
import com.shop.goods.jwt.model.CustomUserAccount;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 장바구니 API. 전부 로그인 필요 → 비로그인 요청은 SecurityConfig가 401 {code: UNAUTHORIZED} 응답.
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // 내 장바구니 조회
    @GetMapping
    public ResponseEntity<List<CartItemDTO>> myCart(
        @AuthenticationPrincipal CustomUserAccount user) {
        return ResponseEntity.ok(cartService.getMyCart(user.getUsername()));
    }

    // 장바구니 담기 (같은 상품이면 수량 +)
    @PostMapping
    public ResponseEntity<CartItemDTO> addItem(@AuthenticationPrincipal CustomUserAccount user,
        @Valid @RequestBody CartAddDTO cartAddDTO) {
        return ResponseEntity.ok(cartService.addItem(user.getUsername(), cartAddDTO));
    }

    // 수량 변경
    @PatchMapping("/{cartItemId}")
    public ResponseEntity<CartItemDTO> updateQuantity(
        @AuthenticationPrincipal CustomUserAccount user,
        @PathVariable Long cartItemId,
        @Valid @RequestBody CartUpdateDTO cartUpdateDTO) {
        return ResponseEntity.ok(
            cartService.updateQuantity(user.getUsername(), cartItemId, cartUpdateDTO.getQuantity()));
    }

    // 항목 삭제
    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<?> deleteItem(@AuthenticationPrincipal CustomUserAccount user,
        @PathVariable Long cartItemId) {
        cartService.deleteItem(user.getUsername(), cartItemId);
        return ResponseEntity.ok(Map.of("message", "장바구니에서 삭제했습니다."));
    }
}
