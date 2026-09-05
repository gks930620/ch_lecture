package com.shop.goods.order.repository;

import com.shop.goods.jwt.entity.UserEntity;
import com.shop.goods.order.OrderEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    List<OrderEntity> findByUserEntityOrderByIdDesc(UserEntity userEntity);

    List<OrderEntity> findAllByOrderByIdDesc();
}
