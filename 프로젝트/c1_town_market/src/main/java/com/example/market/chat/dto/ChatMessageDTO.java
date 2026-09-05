package com.example.market.chat.dto;

import lombok.*;

/**
 * STOMP로 주고받는 채팅 메시지 DTO
 *
 * 클라이언트 → /pub/chat/message (SEND) → 서버가 DB 저장 후
 * /sub/chat/room/{roomId} 구독자에게 그대로 브로드캐스트.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDTO {

    private Long roomId;    // 채팅방 ID
    private String sender;  // 발신자 닉네임
    private String message; // 메시지 내용
}
