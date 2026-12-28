package com.example.market.common.config;

import com.example.market.chat.ChatService;
import com.example.market.user.CustomUserAccount;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * 클라이언트 → 서버로 들어오는 STOMP 프레임 검사.
 *
 * 화면을 막는 것만으로는 부족하다. 브라우저 화면을 거치지 않고 STOMP 프레임을 직접 보낼 수 있기 때문이다.
 *   - SEND      : /pub/** 로만 허용. /sub/... 로 직접 보내면 @MessageMapping 메서드를 건너뛰어
 *                 서버의 발신자 확인을 우회할 수 있다.
 *   - SUBSCRIBE : /sub/chat/room/{숫자} 만 허용. /sub/** 처럼 모든 방을 한꺼번에 듣는 것을 막는다.
 *                 그리고 그 거래의 구매자·판매자만 구독할 수 있다.
 *
 * 로그인 여부는 SecurityConfig(/ws-stomp/** authenticated)에서 이미 걸러지고,
 * 이때의 로그인 정보가 모든 프레임에 user(Principal)로 붙어 온다.
 * 예외를 던지면 클라이언트에 ERROR 프레임이 가고 연결이 닫힌다.
 */
@Component
@RequiredArgsConstructor
public class StompSecurityInterceptor implements ChannelInterceptor {

    private static final Pattern ROOM_TOPIC = Pattern.compile("/sub/chat/room/(\\d+)");

    private final ChatService chatService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        String destination = accessor.getDestination();

        if (StompCommand.SEND.equals(accessor.getCommand())) {
            if (destination == null || !destination.startsWith("/pub/")) {
                throw new MessageDeliveryException(message, "이 주소로는 메시지를 보낼 수 없습니다.");
            }
        } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            Matcher matcher = ROOM_TOPIC.matcher(destination == null ? "" : destination);
            if (!matcher.matches()) {
                throw new MessageDeliveryException(message, "이 주소는 구독할 수 없습니다.");
            }
            // 이 방의 대화를 볼 자격이 있는 사람인지 확인 — 구독을 막지 않으면 전송만 막아도 대화가 다 보인다
            CustomUserAccount user = (CustomUserAccount) ((Authentication) accessor.getUser()).getPrincipal();
            if (!chatService.isParticipant(Long.valueOf(matcher.group(1)), user.getId())) {
                throw new MessageDeliveryException(message, "이 채팅방의 참여자가 아닙니다.");
            }
        }
        return message;
    }
}
