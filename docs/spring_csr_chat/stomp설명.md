---
layout: default
title: stomp설명
---

# Spring WebSocket + STOMP 채팅 서버 (spring_csr_chat)

## 이 글의 목적

Spring WebSocket + STOMP로 기본 채팅서버를 만들고,  
Spring Security와 JWT를 이용해 인증 후  
**웹, 앱 모두 같은 채팅방에서 채팅**을 하는 기능을 구현한다.

웹에서는 ajax를 통해 `/api` 요청을 해서 화면을 구성한다.  
*(따로 웹 서버 만들기 귀찮아서 채팅서버에 WebController → return 단순화면 추가)*

즉 security jwt (oauth2 제외) + stomp

---

## 실행 전제 (먼저 확인)

이 문서의 코드를 직접 돌려보려면 아래 3가지가 준비돼 있어야 한다.

| 항목 | 내용 |
|------|------|
| **.env** | 프로젝트 루트 `spring_csr_chat/`의 `.env.example`을 `.env`로 복사하고 `JWT_SECRET_KEY`(32자 이상)를 채운다. `.env`는 `.gitignore` 대상이라 저장소에 없다. 안 채우면 `Could not resolve placeholder 'JWT_SECRET_KEY'`로 기동 실패. |
| **DB** | H2 인메모리(`jdbc:h2:mem:security`) — 설치할 DB 없음. `ddl-auto: create`라 재기동하면 초기화되고 초기 사용자·방은 Initializer가 다시 만든다. |
| **포트** | 8080. 사용 중이면 `application.yml`에 `server.port`를 추가해 변경. |
| **테스트 계정** | 회원가입 화면·API가 없다. `DataInitializer`가 만드는 **`user1`/`pass1`, `user2`/`pass2`, `user3`/`pass3`** 세 계정으로만 로그인한다. |

실행: `./gradlew bootRun` (Windows: `.\gradlew.bat bootRun`) → `http://localhost:8080/loginPage`

채팅은 혼자서는 확인이 어렵다. 브라우저 두 개(또는 일반 창 + 시크릿 창)를 띄워
한쪽은 `user1`, 다른 쪽은 `user2`로 로그인한 뒤 같은 방에 들어가면 주고받는 게 보인다.

---

## Spring WebSocket

웹 소켓은 HTML5에 등장한 실시간 웹 애플리케이션을 위해 설계된 통신 프로토콜이며, TCP 기반으로 연결한다.  
웹 소켓은 신뢰성 있는 데이터 전송을 보장하며, 메시지 경계를 존중하고, 순서가 보장된 양방향 통신을 제공한다.

클라이언트-서버 간 최초 연결이 이루어지면, 이 연결을 통해 양방향 통신을 지속적으로 할 수 있다.  
이 때 데이터는 패킷형태로 전달되며, 전송은 **연결 중단과 추가 HTTP 요청없이** 양방향으로 이뤄진다.

> 첫 연결은 HTTP를 통해 이루어지고, 이후 WS 프로토콜로 중단없이 통신이 이루어진다.  
> 이 때 HTTP 첫 연결을 **HTTP 핸드쉐이크**라고 한다.  
> TCP 기반 위에 HTTP 핸드쉐이크 후, TCP 기반 위에 WS 프로토콜 통신.

---

## STOMP

STOMP는 **Simple Text Oriented Messaging Protocol**의 약자로  
메시징 시스템 간에 데이터를 교환하기 위한 간단하면서도 유연한 텍스트 기반 프로토콜이다.  
웹 소켓 기반으로 동작하며, 메시징 애플리케이션에서 표준 프로토콜로 채택되어 있다.

STOMP는 WebSocket에는 없는 **Pub/Sub 구조**를 가지고 있다.
- **발행자(Publisher)** 가 특정 토픽이나 큐에 메시지를 생성하고 발행한다.
- **메시지 브로커(Message Broker)** 가 발행된 메시지를 관리한다.
- **구독자(Subscriber)** 는 특정 주제나 큐에 구독할 수 있고, 브로커는 등록된 모든 구독자에게 해당 주제의 메시지를 전달한다.

순수 WebSocket만 쓰면 "누가 어느 방에 있는지", "누구에게 메시지를 전달할지"를 서버가 직접 코드로 관리해야 한다.  
반면 STOMP는 **Pub/Sub(구독) 구조**를 제공하므로, 특정 방(주제)을 구독한 모든 사람에게 한 번에 메시지를 보내는 **1:N 브로드캐스트**를 직접 구현하지 않아도 된다.

> ⚠️ **메시지 보관/전달 보장에 대한 오해 주의**  
> 이 프로젝트는 스프링 내장 **SimpleBroker**(`enableSimpleBroker`)를 브로커로 쓴다.  
> SimpleBroker는 메시지를 **메모리에서 중계만** 할 뿐, 저장(영속화)하거나 전달을 보장하지 않는다.  
> 즉 연결이 끊긴 동안 오지 못한 메시지는 되살아나지 않는다.  
> 메시지 영속화·전달 보장·클러스터 확장이 필요하면 RabbitMQ 같은 **외부 메시지 브로커**를 STOMP 브로커로 연결해야 한다.

> 여기서 발행자는 메세지를 보내는 사람이고,  
> 구독자가 구독하는 '특정 주제'는 **채팅방** 정도로 생각하면 된다.  
> STOMP 없이 웹 소켓만 사용하면 채팅방 기능을 직접 코딩해야 하지만,  
> STOMP를 이용하면 채팅방 기능이 이미 만들어져있다고 생각하면 된다.

---

## Spring WebSocket 채팅 동작 과정

### 1. WebSocket 서버 생성

![WebSocket 서버 생성](spring_csr_chat_images/stomp설명이미지들/img.png)

`WebSocketMessageBrokerConfigurer`를 구현한 `WebSocketConfig`를 Spring에 등록하면  
Spring 서버 안에 WebSocket 서버가 생긴다.

### 2. HTTP 핸드쉐이크 (물리적 연결)

![HTTP 핸드쉐이크](spring_csr_chat_images/stomp설명이미지들/img_1.png)

클라이언트가 `new SockJS("/ws-chat")`을 하는 순간 웹 소켓 서버와 **HTTP 핸드쉐이크**를 한다.  
이 때 `localhost:8080/ws-chat` 요청은 HTTP 요청이기 때문에 **Spring Security의 HTTP 설정**의 영향을 받는다.  
여기까지하면 클라이언트와 서버가 **물리적인 연결만** 된 것이다.

### 3. STOMP 프로토콜 선언

![STOMP over](spring_csr_chat_images/stomp설명이미지들/img_2.png)

물리적인 연결이 된 후에 STOMP 방식으로 메시지를 주고받겠다고 선언한다. (`Stomp.over`)

### 4. STOMP Connect + JWT 인증

![STOMP Connect](spring_csr_chat_images/stomp설명이미지들/img_3.png)

Connect를 하는 순간부터 **웹 소켓 인터셉터(ChannelInterceptor)** 가 작동하는데, 여기서는 Connect 때 **JWT 인증**을 한다.

HttpSession처럼 웹 소켓 서버도 각각의 클라이언트를 식별할 수 있는 **Session**이 있는데,  
인증 후 이 Session에 `UsernamePasswordAuthenticationToken`을 저장한다.  
이후에는 클라이언트가 유저 이름을 메시지에 보내지 않아도 서버에서 유저이름을 알 수 있다.

또 연결에 성공하면 `WebSocketEventListener`에 의해 **연결성공 이벤트**가 실행된다.  
이 때 같은 방에 있는 사람들한테만 메세지를 전송한다. ("~~님이 입장했습니다.")

> **참고:** 웹 소켓 서버의 인터셉터는 HTTP 핸드쉐이크부터 동작할 수 있다.  
> 이 때의 인터셉터는 `HandshakeInterceptor`이고,  
> CONNECT, SUBSCRIBE, SEND, DISCONNECT 등에서 동작하는 인터셉터는 `ChannelInterceptor`이다.  
> 여기서는 `ChannelInterceptor`를 통해 **Connect일 때 JWT 인증**을 하고, SEND·SUBSCRIBE일 때는 인증을 마친 연결인지와 목적지가 올바른지를 확인한다.

### 5. Subscribe (방 입장)

![Subscribe](spring_csr_chat_images/stomp설명이미지들/img_4.png)

그 후 `subscribe("/sub/room/1")`을 통해 1번 방에 입장한다.

### 6. Send (메시지 전송)

![Send 1](spring_csr_chat_images/stomp설명이미지들/img_5.png) ![Send 2](spring_csr_chat_images/stomp설명이미지들/img_6.png)

이후에는 `send("/pub/room/1")`을 통해 C1이 메세지를 보내면  
웹 소켓 서버는 room/1에 있는 c1, c2한테 메세지를 전부 보낸다.

연결할 때 유저정보를 웹 소켓 세션에 저장했기 때문에  
msg를 서버가 받은 다음 유저정보를 같이 보낸다. (가공)  
클라이언트는 유저정보를 굳이 보내지 않는다.  
(인증 없이 Spring WebSocket만 할 때 `{user: "user1", msg: "내용"}`, 이 프로젝트에서는 `{content: "내용"}`만 보냄)

> **참고:**
> - `/ws-chat` 순간이나 매 메시지마다 JWT 인증을 할 수도 있지만, 여기서는 **JWT 검증은 Connect 때 한 번만** 했다. (이후 프레임은 세션에 저장된 인증 정보를 확인한다)
> - 인터셉터는 Connect 뿐만 아니라 매번 메시지 보낼 때마다 거치게 된다. (다만 Connect가 아닐 때는 그냥 통과)
> - 채팅과 별개로 방 정보(`/api/rooms`, `/api/room/**`)도 Spring Security 인증이 필요하다.

---

## 동작 이미지

![웹 채팅방 입장](spring_csr_chat_images/stomp설명이미지들/img_7.png)

![앱에서도 참여](spring_csr_chat_images/stomp설명이미지들/img_8.png)

user1(왼쪽 브라우저), user3(앱), user2(오른쪽 브라우저) 순으로 입장했다.

![채팅 진행](spring_csr_chat_images/stomp설명이미지들/img_9.png)

![퇴장](spring_csr_chat_images/stomp설명이미지들/img_10.png)

user1(왼쪽 브라우저), user3(앱)이 퇴장한 모습.

![방 목록과 퇴장 후 채팅방](spring_csr_chat_images/stomp설명이미지들/img_11.png)

퇴장한 클라이언트는 방 목록 화면(`/rooms`, 앱의 채팅방 목록)으로 돌아가 있고,
아직 방에 남아 있는 user2의 화면(오른쪽)에는 그동안의 대화가 그대로 남아 있다.
웹과 앱이 **같은 `/api/rooms` 응답으로 같은 방 목록**을 그린다는 점도 함께 볼 것.
(서버가 메시지를 저장하지 않으므로, 새로 들어온 사람에게는 이전 대화가 보이지 않는다)

---

## Spring 채팅 코드 설명

채팅과 관련된 핵심 코드만 설명한다.  
그 외의 코드(방 관리, 유저, JWT 등)는 소스 코드 참고.

간단히 설명하면:
- 웹의 화면은 단순 html을 반환하는 `WebController`가 있고,
- 실제 화면 데이터(방 정보 등)는 html에서 jQuery ajax로 `/api/rooms`, `/api/room/**`로 요청한다.
- JWT 토큰은 `localStorage`에 저장하고, 서버에 인증할 때 `Authorization: Bearer {token}` 형식으로 보낸다.

---

## Spring Security

Spring Security JWT 기본 기능은 별도 참고.  
(이 프로젝트의 `security/` 패키지에 구현되어 있음)

```java
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService customUserDetailsService;
    private final AuthenticationConfiguration authenticationConfiguration;
    private final RefreshService refreshService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(form -> form.disable())
            .logout(logout -> logout.disable())
            .httpBasic(basic -> basic.disable());

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/login", "/loginPage", "/api/refresh/reissue", "/home", "/", "/rooms", "/room/**",
                    "/ws-chat", "/ws-chat/**",
                    "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html"
                ).permitAll()
                .requestMatchers("/api/me").authenticated()
                .requestMatchers("/api/rooms", "/api/room/**").authenticated()
                .requestMatchers("/api/logout").authenticated()
            );

        http
            .userDetailsService(customUserDetailsService)
            .addFilterAt(
                new JwtLoginFilter(authenticationConfiguration.getAuthenticationManager(), jwtUtil, refreshService),
                UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(
                new JwtAccessTokenCheckAndSaveUserInfoFilter(jwtUtil, customUserDetailsService),
                UsernamePasswordAuthenticationFilter.class);

        http
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    // ... 에러 원인에 따라 분기 처리 (토큰만료, 로그인실패 등)
                })
            );
        return http.build();
    }
}
```

**핵심 포인트:**
- `/ws-chat`, `/ws-chat/**`는 `permitAll` → 웹 소켓 **HTTP 핸드쉐이크 자체는 인증 불필요**
- `/api/rooms`, `/api/room/**` → `authenticated` → 채팅방 정보는 **인증 필요**
- 웹 소켓 인증은 STOMP Connect 단계에서 하며, 이는 **Spring Security가 아니라 WebSocket ChannelInterceptor에서 처리**

**필터 흐름:**
1. `JwtLoginFilter` — `/login` 요청 시 username/password 검증 → Access Token + Refresh Token 발급 → `RefreshService`를 통해 Refresh Token DB 저장
2. `JwtAccessTokenCheckAndSaveUserInfoFilter` — 매 HTTP 요청마다 Access Token 검증 → `SecurityContext`에 인증정보 저장

---

## Spring WebSocket + STOMP 채팅서버 구현

### WebSocketConfig

```java
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-chat")     // 웹소켓 엔드포인트
            .setAllowedOriginPatterns("*")   // 모든 출처 허용 (CORS)
            .withSockJS();                   // SockJS fallback 허용
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes("/pub");  // 클라이언트 → 서버
        registry.enableSimpleBroker("/sub");                 // 서버 → 클라이언트 (구독)
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new JwtChannelInterceptor(jwtUtil, customUserDetailsService));
    }
}
```

- `/pub` — 클라이언트가 메시지를 **보낼 때** 사용하는 prefix. `send("/pub/room/1")`
- `/sub` — 클라이언트가 메시지를 **받기 위해 구독**할 때 사용하는 prefix. `subscribe("/sub/room/1")`
- `SockJS` — WebSocket 연결 실패 시 HTTP Streaming, Long Polling 등으로 전환해 연결을 시도

---

### JwtChannelInterceptor

```java
@RequiredArgsConstructor
public class JwtChannelInterceptor implements ChannelInterceptor {

    private static final Pattern ROOM_TOPIC = Pattern.compile("/sub/room/\\d+");

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);  //매 새로운 메시지마다 생성됨.
        StompCommand command = accessor.getCommand();

        if (command == null) {
            return message;  //하트비트
        }

        switch (command) {
            case CONNECT, STOMP -> authenticate(message, accessor);
            case SEND -> {
                requireAuthenticated(message, accessor);
                String destination = accessor.getDestination();
                if (destination == null || !destination.startsWith("/pub/")) {
                    throw new MessageDeliveryException(message, "이 주소로는 메시지를 보낼 수 없습니다.");
                }
            }
            case SUBSCRIBE -> {
                requireAuthenticated(message, accessor);
                String destination = accessor.getDestination();
                if (destination == null || !ROOM_TOPIC.matcher(destination).matches()) {
                    throw new MessageDeliveryException(message, "이 주소는 구독할 수 없습니다.");
                }
            }
            default -> {
                //DISCONNECT, UNSUBSCRIBE 등은 그대로 통과
            }
        }
        return message;
    }

    //접속 프레임의 JWT 토큰을 검증하고, 웹소켓 세션에 사용자 정보를 저장한다.
    private void authenticate(Message<?> message, StompHeaderAccessor accessor) {
        String token = accessor.getFirstNativeHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            // JWT가 없거나 잘못된 경우
            throw new MessageDeliveryException(message, "인증이 필요합니다.");
        }

        token = token.substring(7);
        String username = jwtUtil.validateAndExtractUsername(token);   //access 토큰일 때만 username을 돌려준다.
        if (username == null) {
            throw new MessageDeliveryException(message, "유효하지 않은 토큰입니다.");
        }

        //정상적으로 검증된 경우, 사용자 인증 정보 설정
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
            userDetails, null, userDetails.getAuthorities());

        accessor.getSessionAttributes()
            .put("user", authenticationToken);  //연결할 때 session에 한번 저장 (HttpSession아님. 웹소켓세션)
        accessor.getSessionAttributes().put("roomId", accessor.getFirstNativeHeader(
            "roomId"));  //연결할 때 session에 한번 저장 (HttpSession아님. 웹소켓세션)   , 프론트에서 roomId 항상 온다고 가정.
        accessor.setUser(authenticationToken);
    }

    //CONNECT를 통과한 세션인지 확인 (CONNECT를 건너뛰고 SEND/SUBSCRIBE만 보내는 것 방지)
    private void requireAuthenticated(Message<?> message, StompHeaderAccessor accessor) {
        if (accessor.getSessionAttributes() == null || accessor.getSessionAttributes().get("user") == null) {
            throw new MessageDeliveryException(message, "인증이 필요합니다.");
        }
    }
}
```

**동작:**

| 프레임 | 검사 내용 |
|---|---|
| `CONNECT`, `STOMP` | `Authorization` 헤더의 **access 토큰** 검증 → 성공하면 `user`, `roomId`를 **웹소켓 세션**에 저장 |
| `SEND` | 접속 인증을 마쳤는가 + 목적지가 `/pub/**`인가 |
| `SUBSCRIBE` | 접속 인증을 마쳤는가 + 목적지가 `/sub/room/{숫자}`인가 |
| 그 외 | 통과 |

**왜 CONNECT만 검사하면 안 되나?**
공격자는 우리 화면을 쓰지 않고 STOMP 프레임을 직접 만들어 보낼 수 있다. CONNECT만 검사하면 이런 일이 생긴다.

- **발신자 위조**: `/pub`이 아니라 `/sub/room/1`로 직접 SEND하면, 메시지 브로커가 구독자에게 **그대로** 전달한다.
  `ChatController`를 거치지 않으니 `{"sender":"user1"}`처럼 남의 이름을 쓸 수 있다.
- **도청**: CONNECT를 건너뛰거나, CONNECT와 같은 접속 명령인 `STOMP` 프레임을 쓰면 토큰 없이 구독할 수 있다.
- **refresh 토큰으로 접속**: 서명만 확인하면 refresh 토큰도 통과한다. 그래서 `validateAndExtractUsername()`이 `token_type`이 `access`인지까지 확인한다.

**왜 `return null`이 아니라 예외인가?**
`null`을 반환하면 메시지가 조용히 버려질 뿐이라 클라이언트는 실패한 줄 모르고 계속 기다린다.
예외를 던지면 서버가 **ERROR 프레임**을 보내고 연결을 닫아서, 화면의 `connect` 실패 콜백이 실행된다.

이 규칙은 `src/test/.../StompSecurityIntegrationTest`가 프레임을 직접 보내며 확인한다.

> **아직 남은 한계**: 로그인한 사용자는 어느 방이든 들어갈 수 있다(방마다 참여자 개념이 없음). 비공개 방이 필요하면 SUBSCRIBE에서 참여자인지도 확인해야 한다.
> 또 접속한 뒤에는 토큰이 만료되거나 로그아웃해도 연결이 끊길 때까지 유지된다.

---

### ChatController

```java
@Controller
@RequiredArgsConstructor
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;

    // 클라이언트 → 서버 (send일 때만 옴)
    @MessageMapping("/room/{roomId}")
    public void sendMessage(
        @DestinationVariable String roomId,
        ChatMessage message,
        Message<?> msg
    ) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(msg);
        Object sessionUser = accessor.getSessionAttributes().get("user");
        Authentication auth = (Authentication) sessionUser;
        String username = auth.getName();
        message.setSender(username);
        messagingTemplate.convertAndSend("/sub/room/" + roomId, message);
    }
}
```

**동작:**
1. 클라이언트가 `/pub/room/{roomId}`로 메시지를 보내면 이 메소드가 실행됨
2. 웹소켓 세션에서 인증정보(user)를 꺼내서 sender로 설정
3. `convertAndSend`로 해당 방 구독자들에게 메시지 전송

---

### WebSocketEventListener

```java
@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final SimpMessagingTemplate messagingTemplate;

    // 연결됐을 때 한번 실행 (순서: JwtChannelInterceptor → 연결 → 여기)
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Authentication auth = (Authentication) accessor.getSessionAttributes().get("user");
        String roomId = (String) accessor.getSessionAttributes().get("roomId");

        if (auth != null && roomId != null) {  // roomId 없으면 "/sub/room/null"로 전송되므로 퇴장과 동일하게 체크
            String username = auth.getName();
            messagingTemplate.convertAndSend("/sub/room/" + roomId, username + "님이 입장했습니다.");
        }
    }

    // 연결 해제 (뒤로가기, 브라우저 종료 등 모두 감지)
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Authentication auth = (Authentication) accessor.getSessionAttributes().get("user");
        String roomId = (String) accessor.getSessionAttributes().get("roomId");

        if (auth != null && roomId != null) {
            String username = auth.getName();
            messagingTemplate.convertAndSend("/sub/room/" + roomId, username + "님이 퇴장했습니다.");
        }
    }
}
```

**동작:**
- **입장 이벤트:** STOMP Connect 성공 시 해당 방에 "~~님이 입장했습니다." 메시지 전송
- **퇴장 이벤트:** Disconnect 시 (브라우저 종료, 뒤로가기 등 모두 감지) "~~님이 퇴장했습니다." 메시지 전송

> **주의 — 메시지 형태가 두 가지다.**
> - 일반 채팅은 `ChatController`가 `ChatMessage` **객체**(`{sender, content}`)를 보낸다.
> - 입장/퇴장은 위 리스너가 `username + "님이 입장했습니다."` 같은 **순수 문자열**을 보낸다.
>
> 그래서 클라이언트에서 `JSON.parse(message.body)`를 그냥 호출하면 문자열 메시지에서 예외가 난다.
> 아래 `room.html`이 `try/catch`로 감싸 문자열이면 `{ content: ... }`로 만들어 주는 이유가 이것이다.
> (학습용으로는 입장/퇴장도 `ChatMessage`(sender=null)로 통일해 보내면 클라이언트 분기가 더 단순해진다.)

---

### room.html (클라이언트)

```javascript
$(document).ready(function() {
    const token = localStorage.getItem("accessToken");
    const roomId = window.location.pathname.split("/").pop();

    // ✅ 사용자 입력 이스케이프 (XSS 방지)
    // 채팅 내용·보낸사람 이름은 다른 사용자가 입력한 값이라 그대로 HTML에 넣으면 태그가 실행된다.
    function escapeHtml(text) {
        const div = document.createElement("div");
        div.textContent = text == null ? "" : String(text);
        return div.innerHTML;   // 특수문자가 &lt; &gt; &amp; 로 바뀐 문자열
    }

    // 현재 로그인한 사용자 이름 가져오기
    let currentUser = null;
    $.ajax({
        url: `/api/me`,
        method: "GET",
        headers: { "Authorization": "Bearer " + token },
        async: false,
        success: function(res) { currentUser = res.username; }
    });

    // STOMP 연결
    const socket = new SockJS('/ws-chat');          // 1. HTTP 핸드쉐이크
    const stompClient = Stomp.over(socket);         // 2. STOMP 프로토콜 선언

    stompClient.connect(
        { Authorization: "Bearer " + token, "roomId": roomId },  // 3. Connect (JWT 인증)
        function(frame) {
            // 4. 구독 (방 입장)
            stompClient.subscribe(`/sub/room/${roomId}`, function(message) {
                let msg;
                try {
                    msg = JSON.parse(message.body);        // 일반 채팅: {sender, content} 객체
                } catch (e) {
                    msg = { content: message.body };       // 입장/퇴장: 순수 문자열 → 객체로 감싸기
                }

                // 화면에 넣기 전에 반드시 이스케이프
                const safeContent = escapeHtml(msg.content);
                const safeSender = escapeHtml(msg.sender);

                if (!msg.sender) {
                    // 시스템 메시지 (입장/퇴장)
                    $('#chatList').append(`<li class="system-msg">${safeContent}</li>`);
                } else if (msg.sender === currentUser) {
                    // 내가 보낸 메시지
                    $('#chatList').append(`<li class="my-msg"><b>${safeSender}</b>: ${safeContent}</li>`);
                } else {
                    // 남이 보낸 메시지
                    $('#chatList').append(`<li class="other-msg"><b>${safeSender}</b>: ${safeContent}</li>`);
                }
            });
        }
    );

    // 5. 메시지 보내기
    $('#sendBtn').click(function() {
        const msg = $('#msgInput').val();
        stompClient.send(`/pub/room/${roomId}`, {}, JSON.stringify({ content: msg }));
        $('#msgInput').val('');
    });
});
```

**클라이언트 흐름 요약:**
1. `new SockJS('/ws-chat')` → HTTP 핸드쉐이크 (Security `permitAll`)
2. `Stomp.over(socket)` → STOMP 프로토콜 선언
3. `stompClient.connect(헤더)` → JWT 토큰 + roomId를 헤더에 담아 Connect (ChannelInterceptor에서 인증)
4. `stompClient.subscribe('/sub/room/{roomId}')` → 채팅방 구독
5. `stompClient.send('/pub/room/{roomId}')` → 메시지 전송

---

## 프로젝트 구조

```
com.chat/
├── DemoApplication.java          # Spring Boot 메인
├── WebController.java            # 단순 화면 반환 (home, loginPage, rooms, room)
├── DataInitializer.java          # 초기 사용자 3명 생성
├── RoomDataInitializer.java      # 초기 채팅방 3개 생성
├── OpenApiConfig.java            # Swagger 설정
├── security/                     # JWT + Spring Security
│   ├── config/SecurityConfig.java
│   ├── filter/JwtLoginFilter.java
│   ├── filter/JwtAccessTokenCheckAndSaveUserInfoFilter.java
│   ├── JwtUtil.java
│   ├── entity/UserEntity.java
│   ├── entity/RefreshEntity.java
│   ├── model/CustomUserAccount.java
│   ├── repository/UserRepository.java
│   ├── repository/RefreshRepository.java
│   ├── service/CustomUserDetailsService.java
│   ├── service/RefreshService.java
│   ├── controller/UserController.java
│   ├── controller/RefreshController.java
│   └── controller/LogoutController.java
└── stomp/                        # WebSocket + STOMP 채팅
    ├── config/WebSocketConfig.java
    ├── config/WebSocketEventListener.java
    ├── interceptor/JwtChannelInterceptor.java
    ├── controller/ChatController.java
    ├── controller/RoomController.java
    ├── service/RoomService.java
    ├── entity/RoomEntity.java
    ├── model/ChatMessage.java
    ├── model/RoomDTO.java
    └── repository/RoomRepository.java
```

---

## 전체 흐름 요약

```
[클라이언트]                                   [서버]
    │                                            │
    │── POST /login (username, password) ──────→ │ JwtLoginFilter
    │←── {access_token, refresh_token} ─────────│
    │                                            │
    │── new SockJS("/ws-chat") ────────────────→ │ HTTP 핸드쉐이크 (Security permitAll)
    │                                            │
    │── Stomp.over(socket) ────────────────────→ │ STOMP 프로토콜 선언
    │                                            │
    │── stompClient.connect(JWT, roomId) ──────→ │ JwtChannelInterceptor (JWT 인증)
    │                                            │ → 웹소켓 세션에 user, roomId 저장
    │                                            │ → WebSocketEventListener (입장 메시지)
    │                                            │
    │── subscribe("/sub/room/1") ──────────────→ │ 1번 방 구독
    │                                            │
    │── send("/pub/room/1", {content}) ────────→ │ ChatController.sendMessage()
    │                                            │ → 세션에서 user 꺼내서 sender 설정
    │←── {sender, content} ─────────────────────│ → convertAndSend → 구독자들에게 전달
    │                                            │
    │── (브라우저 종료/뒤로가기) ───────────────→ │ WebSocketEventListener (퇴장 메시지)
```

