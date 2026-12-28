package com.test.test.stomp.interceptor;

import com.test.test.jwt.JwtUtil;
import com.test.test.jwt.service.CustomUserDetailsService;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/**
 * 클라이언트 → 서버로 들어오는 모든 STOMP 프레임을 검사한다.
 *
 * CONNECT 때만 확인하면 부족하다. 클라이언트는 우리 화면(JS)이 아니라 직접 만든 프레임도 보낼 수 있기 때문이다.
 *   - CONNECT / STOMP : 토큰 검증 (STOMP 1.1부터 "STOMP" 프레임도 접속 명령이다)
 *   - SEND            : 접속 인증을 마쳤고 /pub/** 로 보낼 때만 허용
 *                       (/sub/room/1 로 직접 보내면 ChatController를 건너뛰어 발신자를 위조할 수 있다)
 *   - SUBSCRIBE       : 접속 인증을 마쳤고 /sub/room/{숫자} 일 때만 허용 (/sub/** 로 전체 도청하는 것 방지)
 *
 * 거부할 때 null을 반환하면 메시지만 조용히 버려져 클라이언트가 실패를 알 수 없다.
 * 예외를 던지면 서버가 ERROR 프레임을 보내고 연결을 닫는다.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class JwtChannelInterceptor implements ChannelInterceptor {

    private static final Pattern ROOM_TOPIC = Pattern.compile("/sub/room/\\d+");

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        StompCommand command = accessor.getCommand();

        if (command == null) {
            return message;  // 하트비트
        }

        switch (command) {
            case CONNECT, STOMP -> authenticate(message, accessor);
            case SEND -> {
                requireAuthenticated(message, accessor);
                String destination = accessor.getDestination();
                if (destination == null || !destination.startsWith("/pub/")) {
                    throw new MessageDeliveryException(message, "Sending to this destination is not allowed");
                }
            }
            case SUBSCRIBE -> {
                requireAuthenticated(message, accessor);
                String destination = accessor.getDestination();
                if (destination == null || !ROOM_TOPIC.matcher(destination).matches()) {
                    throw new MessageDeliveryException(message, "Subscribing to this destination is not allowed");
                }
            }
            default -> {
                // DISCONNECT, UNSUBSCRIBE 등은 그대로 통과
            }
        }
        return message;
    }

    /** 접속 프레임의 토큰을 검증하고, 웹소켓 세션에 사용자 정보를 저장한다 */
    private void authenticate(Message<?> message, StompHeaderAccessor accessor) {
        String username = null;

        // 1. STOMP Authorization 헤더에서 JWT 추출 (앱 클라이언트용)
        String token = accessor.getFirstNativeHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            username = jwtUtil.validateAndExtractUsername(token);
        }

        // 2. 헤더에 없으면 HttpHandshakeInterceptor가 쿠키에서 추출해둔 username 사용 (브라우저용)
        if (username == null && accessor.getSessionAttributes() != null) {
            Object cookieUsername = accessor.getSessionAttributes().get("cookieUsername");
            if (cookieUsername instanceof String) {
                username = (String) cookieUsername;
            }
        }

        if (username == null) {
            log.warn("WebSocket CONNECT 인증 실패 - 유효한 토큰 없음");
            throw new MessageDeliveryException(message, "Authentication required");
        }

        // 인증 정보 설정
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        UsernamePasswordAuthenticationToken authenticationToken =
            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

        accessor.getSessionAttributes().put("user", authenticationToken);
        accessor.getSessionAttributes().put("roomId",
            accessor.getFirstNativeHeader("roomId"));
        accessor.setUser(authenticationToken);

        log.debug("WebSocket CONNECT 인증 성공: {}", username);
    }

    /** CONNECT를 통과한 세션인지 확인 (CONNECT를 건너뛰고 SEND/SUBSCRIBE만 보내는 것 방지) */
    private void requireAuthenticated(Message<?> message, StompHeaderAccessor accessor) {
        if (accessor.getSessionAttributes() == null || accessor.getSessionAttributes().get("user") == null) {
            throw new MessageDeliveryException(message, "Authentication required");
        }
    }
}
