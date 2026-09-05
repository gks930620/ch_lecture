package com.shop.goods.cart.repository;

import com.shop.goods.cart.CartItemEntity;
import com.shop.goods.jwt.entity.UserEntity;
import com.shop.goods.product.ProductEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItemEntity, Long> {

    List<CartItemEntity> findByUserEntityOrderByIdAsc(UserEntity userEntity);

    CartItemEntity findByUserEntityAndProductEntity(UserEntity userEntity, ProductEntity productEntity);

    void deleteByUserEntity(UserEntity userEntity);
}
