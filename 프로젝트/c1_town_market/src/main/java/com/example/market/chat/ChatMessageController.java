package com.example.market.chat;

import com.example.market.chat.dto.ChatMessageDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Controller;

/**
 * STOMP 메시지 컨트롤러
 *
 * 클라이언트 → /pub/chat/message (SEND)
 * 서버 → DB 저장 → /sub/chat/room/{roomId} 로 브로드캐스트
 *
 * ※ WebSocket 자체에는 별도 보안을 적용하지 않는다 (강의 구성과 동일).
 *   채팅방 입장 페이지(GET /chat/rooms/{id})에서 참여자 확인을 한다.
 */
@Controller
@RequiredArgsConstructor
public class ChatMessageController {

    private final SimpMessageSendingOperations messageSendingOperations;
    private final ChatService chatService;

    @MessageMapping("/chat/message")
    public void message(ChatMessageDTO message) {
        // 1) DB 저장 — 채팅방에 다시 들어와도 대화가 남는다
        chatService.saveMessage(message);

        // 2) 이 채팅방을 구독한 클라이언트(구매자·판매자)에게 전송
        messageSendingOperations.convertAndSend(
                "/sub/chat/room/" + message.getRoomId(),
                message
        );
    }
}
