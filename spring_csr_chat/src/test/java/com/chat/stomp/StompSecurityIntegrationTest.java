package com.chat.stomp;

import com.chat.security.JwtUtil;
import java.net.URI;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 채팅(STOMP) 인가 테스트.
 * 화면(JS)을 거치지 않고 STOMP 프레임을 직접 만들어 보낸다 — 공격자는 우리 화면을 쓰지 않기 때문이다.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "jwt.secret=test-secret-key-only-for-junit-0123456789"  // .env 없이도 테스트가 돌도록
)
class StompSecurityIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    JwtUtil jwtUtil;

    @Test
    @DisplayName("서버가 발신자를 채우므로 sender를 위조해도 로그인한 아이디로 전달된다")
    void sender_is_filled_by_server() throws Exception {
        Client client = connect(jwtUtil.createAccessToken("user1"));
        client.subscribe("/sub/room/1");
        client.send("/pub/room/1", "{\"sender\":\"user2\",\"content\":\"hi-1\"}");

        assertThat(client.awaitContaining("hi-1")).contains("\"sender\":\"user1\"");
    }

    @Test
    @DisplayName("/sub 으로 직접 SEND 하면 차단되고 구독자에게 전달되지 않는다")
    void send_to_broker_destination_is_rejected() throws Exception {
        Client victim = connect(jwtUtil.createAccessToken("user1"));
        victim.subscribe("/sub/room/1");
        Client attacker = connect(jwtUtil.createAccessToken("user2"));
        attacker.send("/sub/room/1", "{\"sender\":\"user3\",\"content\":\"forged\"}");

        assertThat(attacker.await("ERROR")).isNotNull();
        assertThat(victim.awaitContaining("forged")).isNull();
    }

    @Test
    @DisplayName("토큰 없이는 CONNECT 도 STOMP 프레임도 접속할 수 없다")
    void connect_without_token_is_rejected() throws Exception {
        for (String command : new String[]{"CONNECT", "STOMP"}) {
            Client client = new Client();
            client.frame(command + "\naccept-version:1.2\nhost:localhost\n\n");
            assertThat(client.await("ERROR")).as(command).isNotNull();
        }
    }

    @Test
    @DisplayName("접속(CONNECT)을 건너뛰고 구독·전송하면 차단된다")
    void subscribe_and_send_without_connect_are_rejected() throws Exception {
        Client subscriber = new Client();
        subscriber.subscribe("/sub/room/1");
        assertThat(subscriber.await("ERROR")).isNotNull();

        Client sender = new Client();
        sender.send("/pub/room/1", "{\"content\":\"x\"}");
        assertThat(sender.await("ERROR")).isNotNull();
    }

    @Test
    @DisplayName("refresh 토큰으로는 채팅에 접속할 수 없다")
    void refresh_token_is_rejected() throws Exception {
        Client client = new Client();
        client.frame("CONNECT\naccept-version:1.2\nhost:localhost\nAuthorization:Bearer "
                + jwtUtil.createRefreshToken("user1") + "\nroomId:1\n\n");
        assertThat(client.await("ERROR")).isNotNull();
    }

    @Test
    @DisplayName("와일드카드로 모든 방을 한꺼번에 구독할 수 없다")
    void wildcard_subscription_is_rejected() throws Exception {
        Client client = connect(jwtUtil.createAccessToken("user1"));
        client.subscribe("/sub/**");
        assertThat(client.await("ERROR")).isNotNull();
    }

    private Client connect(String accessToken) throws Exception {
        Client client = new Client();
        client.frame("CONNECT\naccept-version:1.2\nhost:localhost\nAuthorization:Bearer " + accessToken + "\nroomId:1\n\n");
        assertThat(client.await("CONNECTED")).isNotNull();
        return client;
    }

    /** 화면 없이 STOMP 프레임을 직접 주고받는 최소 클라이언트 */
    private class Client extends TextWebSocketHandler {
        private final BlockingQueue<String> received = new LinkedBlockingQueue<>();
        private final WebSocketSession session;

        Client() throws Exception {
            session = new StandardWebSocketClient()
                    .execute(this, new WebSocketHttpHeaders(), URI.create("ws://localhost:" + port + "/ws-chat/websocket"))
                    .get(5, TimeUnit.SECONDS);
        }

        @Override
        protected void handleTextMessage(WebSocketSession session, TextMessage message) {
            received.add(message.getPayload());
        }

        void frame(String frame) throws Exception {
            session.sendMessage(new TextMessage(frame + "\0"));
        }

        void subscribe(String destination) throws Exception {
            frame("SUBSCRIBE\nid:s1\ndestination:" + destination + "\n\n");
            Thread.sleep(200); // 구독이 브로커에 등록될 때까지 잠깐 기다린다
        }

        void send(String destination, String json) throws Exception {
            frame("SEND\ndestination:" + destination + "\ncontent-type:application/json\n\n" + json);
        }

        /** 해당 명령의 프레임이 올 때까지 기다린다. 안 오면 null */
        String await(String command) throws Exception {
            return poll(frame -> frame.startsWith(command + "\n"));
        }

        String awaitContaining(String text) throws Exception {
            return poll(frame -> frame.contains(text));
        }

        private String poll(java.util.function.Predicate<String> condition) throws Exception {
            long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(1500);
            while (System.nanoTime() < deadline) {
                String frame = received.poll(100, TimeUnit.MILLISECONDS);
                if (frame != null && condition.test(frame)) {
                    return frame;
                }
            }
            return null;
        }
    }
}
