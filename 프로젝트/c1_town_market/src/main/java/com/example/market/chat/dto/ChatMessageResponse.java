package com.example.market.chat.dto;

import com.example.market.chat.ChatMessageEntity;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 이전 대화 응답 DTO — 채팅방 입장 시 대화 이력 표시용
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessageResponse {

    private String sender;
    private String message;
    private LocalDateTime sentAt;

    public static ChatMessageResponse from(ChatMessageEntity entity) {
        return ChatMessageResponse.builder()
                .sender(entity.getSenderNickname())
                .message(entity.getMessage())
                .sentAt(entity.getSentAt())
                .build();
    }
}
