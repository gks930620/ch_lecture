package com.example.market.chat;

import com.example.market.chat.dto.ChatMessageDTO;
import com.example.market.user.CustomUserAccount;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

/**
 * STOMP 메시지 컨트롤러
 *
 * 클라이언트 → /pub/chat/message (SEND)
 * 서버 → DB 저장 → /sub/chat/room/{roomId} 로 브로드캐스트
 *
 * 참여자 확인은 세 곳에서 한다. 하나라도 빠지면 그쪽으로 우회할 수 있다.
 *   1) 입장 페이지  : ChatController (GET /chat/rooms/{id})
 *   2) 구독(읽기)   : StompSecurityInterceptor
 *   3) 전송(쓰기)   : 이 메서드
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatMessageController {

    private final SimpMessageSendingOperations messageSendingOperations;
    private final ChatService chatService;

    @MessageMapping("/chat/message")
    public void message(ChatMessageDTO message, Principal principal) {
        CustomUserAccount user = (CustomUserAccount) ((Authentication) principal).getPrincipal();
        if (!chatService.isParticipant(message.getRoomId(), user.getId())) {
            log.warn("참여자가 아닌 메시지 차단: roomId={}, username={}", message.getRoomId(), user.getUsername());
            return;
        }
        // 발신자는 서버가 정한다 — 클라이언트가 보낸 sender를 그대로 쓰면 남의 이름으로 말할 수 있다
        message.setSender(user.getNickname());

        // 1) DB 저장 — 채팅방에 다시 들어와도 대화가 남는다
        chatService.saveMessage(message);

        // 2) 이 채팅방을 구독한 클라이언트(구매자·판매자)에게 전송
        messageSendingOperations.convertAndSend(
                "/sub/chat/room/" + message.getRoomId(),
                message
        );
    }
}
