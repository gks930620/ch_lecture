package com.example.market.common.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket + STOMP 설정 (1:1 거래 채팅용)
 *
 * 동작 흐름:
 *   1. 클라이언트가 /ws-stomp 로 SockJS 연결
 *   2. /sub/chat/room/{roomId} 구독 → 이 채팅방의 메시지 수신
 *   3. /pub/chat/message 로 메시지 전송 → @MessageMapping 으로 라우팅
 *   4. 서버가 /sub/chat/room/{roomId} 로 브로드캐스트
 */
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final StompSecurityInterceptor stompSecurityInterceptor;

    /** 클라이언트가 보내는 모든 STOMP 프레임을 인터셉터로 검사한다 */
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(stompSecurityInterceptor);
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/sub");                 // 구독 경로 (서버 → 클라이언트)
        config.setApplicationDestinationPrefixes("/pub");  // 발행 경로 (클라이언트 → 서버)
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-stomp")
                .withSockJS();  // WebSocket 미지원 브라우저 fallback
    }
}
