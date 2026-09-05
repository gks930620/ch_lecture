package com.vote.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket/STOMP 설정 — 채팅 강의(spring_csr_chat)와 같은 방식.
 * 다른 점(응용 포인트):
 *  - 채팅: 클라이언트 ↔ 서버 양방향 (send + subscribe), CONNECT 때 JWT 검증
 *  - 투표: 서버 → 클라이언트 단방향 브로드캐스트 전용 (subscribe만)
 *    · 참여(한 표)는 REST POST로 받는다. 검증(마감·중복)과 DB 저장이 필요한 "쓰기"라서다.
 *    · 결과 구독은 비로그인도 가능해야 하므로 JwtChannelInterceptor 같은 CONNECT 검증이 없다.
 *    · 클라이언트가 STOMP로 보낼 게 없으니 @MessageMapping 컨트롤러도,
 *      ApplicationDestinationPrefix(/pub)도 필요 없다.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-vote")  // spring 서버 내부의 웹소켓 엔드포인트
            .setAllowedOriginPatterns("*")
            // 모든 출처 허용 (CORS). 실무에서는 내 서비스 도메인만 허용해야 한다.
            .withSockJS();  // WebSocket 연결 실패 시 HTTP 폴백 (채팅 강의와 동일)
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        // 클라이언트가 /topic/vote/{id} 를 구독하면,
        // 서버(VoteController)가 SimpMessagingTemplate.convertAndSend("/topic/vote/{id}", 집계)로
        // 보낸 메시지를 그 투표를 보고 있는 모두가 받는다.
    }
}
