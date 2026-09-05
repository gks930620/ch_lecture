package com.example.market.chat;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatRoomRepository extends JpaRepository<ChatRoomEntity, Long> {

    // 같은 물품 + 같은 구매희망자의 기존 채팅방 찾기 (있으면 재사용)
    Optional<ChatRoomEntity> findByItemIdAndBuyerId(Long itemId, Long buyerId);

    // 내가 참여한 채팅방 목록 (구매자든 판매자든) — 최신 방부터
    List<ChatRoomEntity> findByBuyerIdOrSellerIdOrderByIdDesc(Long buyerId, Long sellerId);
}
