package com.example.market.chat;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.example.market.user.UserEntity;
import com.example.market.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 채팅(STOMP) 인가 테스트.
 * 화면(JS)을 거치지 않고 STOMP 프레임을 직접 만들어 보낸다 — 공격자는 우리 화면을 쓰지 않기 때문이다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:chat-test"  // 실제 ./data 파일을 건드리지 않는다
)
class ChatSecurityIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    ChatService chatService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("로그인하지 않으면 웹소켓에 연결할 수 없다")
    void anonymous_cannot_connect() {
        assertThatThrownBy(() -> new Client(null)).isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("sender를 위조해도 서버가 로그인한 사용자의 닉네임으로 채운다")
    void sender_is_filled_by_server() throws Exception {
        Long roomId = roomOfUser1AndUser2();
        Client client = connect(login("user1"));
        client.subscribe("/sub/chat/room/" + roomId);
        client.send("/pub/chat/message", "{\"roomId\":" + roomId + ",\"sender\":\"위조된이름\",\"message\":\"hi-1\"}");

        String frame = client.awaitContaining("hi-1");
        assertThat(frame).isNotNull().contains("당근이").doesNotContain("위조된이름");
    }

    @Test
    @DisplayName("/sub 으로 직접 SEND 하면 차단되고 구독자에게 전달되지 않는다")
    void send_to_broker_destination_is_rejected() throws Exception {
        Long roomId = roomOfUser1AndUser2();
        Client victim = connect(login("user1"));
        victim.subscribe("/sub/chat/room/" + roomId);
        Client attacker = connect(login("user2"));
        attacker.send("/sub/chat/room/" + roomId, "{\"message\":\"forged\"}");

        assertThat(attacker.await("ERROR")).isNotNull();
        assertThat(victim.awaitContaining("forged")).isNull();
    }

    @Test
    @DisplayName("와일드카드로 모든 방을 한꺼번에 구독할 수 없다")
    void wildcard_subscription_is_rejected() throws Exception {
        Client client = connect(login("user1"));
        client.subscribe("/sub/**");
        assertThat(client.await("ERROR")).isNotNull();
    }

    @Test
    @DisplayName("거래 당사자가 아닌 사람은 1:1 채팅을 읽을 수도 쓸 수도 없다")
    void outsider_cannot_read_or_write() throws Exception {
        Long roomId = roomOfUser1AndUser2();
        Client reader = connect(login(outsider()));
        reader.subscribe("/sub/chat/room/" + roomId);
        assertThat(reader.await("ERROR")).isNotNull();

        Client member = connect(login("user1"));
        member.subscribe("/sub/chat/room/" + roomId);
        Client writer = connect(login(outsider()));
        writer.send("/pub/chat/message", "{\"roomId\":" + roomId + ",\"message\":\"intruder\"}");
        assertThat(member.awaitContaining("intruder")).isNull();
    }

    /** 폼 로그인 후 세션 쿠키 문자열을 돌려준다 */
    private String login(String username) throws Exception {
        CookieManager cookies = new CookieManager();
        HttpClient http = HttpClient.newBuilder().cookieHandler(cookies).build();
        http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/loginProc"))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString("username=" + username + "&password=1234"))
                        .build(),
                HttpResponse.BodyHandlers.discarding());
        return cookies.getCookieStore().getCookies().stream()
                .map(cookie -> cookie.getName() + "=" + cookie.getValue())
                .collect(Collectors.joining("; "));
    }

    /** 물품 1(판매자 user1)에 user2가 말을 건 채팅방 */
    private Long roomOfUser1AndUser2() {
        return chatService.getOrCreateRoom(1L, userRepository.findByUsername("user2").orElseThrow().getId());
    }

    /** 이 거래와 상관없는 제3자 계정 */
    private String outsider() {
        if (userRepository.findByUsername("outsider").isEmpty()) {
            userRepository.save(UserEntity.builder()
                    .username("outsider").password(passwordEncoder.encode("1234"))
                    .nickname("제3자").roles("USER").build());
        }
        return "outsider";
    }

    private Client connect(String cookie) throws Exception {
        Client client = new Client(cookie);
        client.frame("CONNECT\naccept-version:1.2\nhost:localhost\n\n");
        assertThat(client.await("CONNECTED")).isNotNull();
        return client;
    }

    /** 화면 없이 STOMP 프레임을 직접 주고받는 최소 클라이언트 */
    private class Client extends TextWebSocketHandler {
        private final BlockingQueue<String> received = new LinkedBlockingQueue<>();
        private final WebSocketSession session;

        Client(String cookie) throws Exception {
            WebSocketHttpHeaders headers = new WebSocketHttpHeaders();
            if (cookie != null) {
                headers.add("Cookie", cookie);
            }
            session = new StandardWebSocketClient()
                    .execute(this, headers, URI.create("ws://localhost:" + port + "/ws-stomp/websocket"))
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
