package com.shop.goods.order;

import com.shop.goods.cart.CartItemEntity;
import com.shop.goods.cart.repository.CartItemRepository;
import com.shop.goods.common.ShopException;
import com.shop.goods.jwt.entity.UserEntity;
import com.shop.goods.jwt.repository.UserRepository;
import com.shop.goods.order.dto.OrderDTO;
import com.shop.goods.order.repository.OrderRepository;
import com.shop.goods.product.ProductEntity;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;

    /**
     * 주문 생성: 내 장바구니 전체를 주문으로 바꾼다.
     *  1) 장바구니가 비어 있으면 에러
     *  2) 상품마다 재고 확인 → 부족하면 에러 (전체 주문 취소)
     *  3) 재고 차감 + 주문/주문상품 저장 + 장바구니 비우기 + 주문번호 발급
     *
     * @Transactional 이라서 중간에 예외가 나면 전부 롤백된다.
     * (재고는 차감됐는데 주문은 저장 안 되는 "돈이 증발하는" 상황을 막는다)
     *
     * ⚠️ 동시성 한계: "재고 확인 후 차감"은 두 요청이 거의 동시에 들어오면
     *    둘 다 확인 시점에는 재고가 남아 있어서 재고가 음수가 될 수 있다.
     *    (주문 버튼 연타, 동시 주문) 이 참고 구현은 강의에서 배운 범위(확인 후 차감 + 트랜잭션)까지만
     *    처리한다. 낙관적 락(@Version) 같은 해결책은 README의 "확장 아이디어" 참고.
     */
    @Transactional
    public OrderDTO createOrder(String username) {
        UserEntity user = userRepository.findByUsername(username);
        List<CartItemEntity> cartItems = cartItemRepository.findByUserEntityOrderByIdAsc(user);

        if (cartItems.isEmpty()) {
            throw new ShopException(HttpStatus.BAD_REQUEST, "CART_EMPTY", "장바구니가 비어 있습니다.");
        }

        OrderEntity order = new OrderEntity();
        order.setOrderNumber(generateOrderNumber());
        order.setUserEntity(user);
        order.setOrderedAt(LocalDateTime.now());

        int totalPrice = 0;
        for (CartItemEntity cartItem : cartItems) {
            ProductEntity product = cartItem.getProductEntity();

            // 재고 확인 → 부족하면 예외 → 트랜잭션 전체 롤백 (이미 차감한 다른 상품 재고도 원상복구)
            if (product.getStock() < cartItem.getQuantity()) {
                throw new ShopException(HttpStatus.CONFLICT, "OUT_OF_STOCK",
                    product.getName() + "의 재고가 부족합니다. (남은 재고: " + product.getStock() + "개)");
            }

            // 재고 차감 (더티 체킹으로 커밋 시점에 UPDATE)
            product.setStock(product.getStock() - cartItem.getQuantity());

            // 주문 상품 스냅샷 저장
            OrderItemEntity orderItem = new OrderItemEntity();
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setPrice(product.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            order.addOrderItem(orderItem);

            totalPrice += product.getPrice() * cartItem.getQuantity();
        }
        order.setTotalPrice(totalPrice);

        orderRepository.save(order);            // cascade로 orderItems도 함께 저장
        cartItemRepository.deleteAll(cartItems); // 주문했으니 장바구니 비우기

        return OrderDTO.from(order);
    }

    // 내 주문 내역 (최신순)
    @Transactional(readOnly = true)
    public List<OrderDTO> getMyOrders(String username) {
        UserEntity user = userRepository.findByUsername(username);
        return orderRepository.findByUserEntityOrderByIdDesc(user).stream()
            .map(OrderDTO::from)
            .toList();
    }

    // 관리자: 전체 주문 조회 (최신순)
    @Transactional(readOnly = true)
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAllByOrderByIdDesc().stream()
            .map(OrderDTO::from)
            .toList();
    }

    // 주문번호 발급: ORD-날짜-랜덤6자리 (예: ORD-20260905-A1B2C3)
    private String generateOrderNumber() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "ORD-" + date + "-" + random;
    }
}
