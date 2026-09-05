package com.example.market.chat;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessageEntity, Long> {

    // 채팅방의 이전 대화 (오래된 것부터)
    List<ChatMessageEntity> findByRoomIdOrderByIdAsc(Long roomId);
}
