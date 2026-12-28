# 🥕 우리동네마켓 — 구간 C-1 참고 구현 (모범답안)

당근마켓의 축소판. 물품을 올리고, 1:1 채팅으로 거래를 잡는 **Spring Boot SSR 웹 서비스**입니다.

- 스펙 문서: [구간별 미니 프로젝트 주제 — C-1](../../docs/프로젝트주제/index.md)
- 대상: `spring_ssr` ~ `spring_ssr_security_oauth2_chat` 강의를 마친 입문자
- 스택: Spring Boot 3.4.2 · Java 17 · Thymeleaf · JPA · Spring Security(세션) · WebSocket/STOMP · H2

## 실행 방법 (클론 직후 바로 됩니다)

```bash
cd 프로젝트/c1_town_market
./gradlew bootRun        # Windows: gradlew.bat bootRun
```

브라우저에서 http://localhost:8080 접속.

- DB는 **H2 파일 모드**(`./data/market.mv.db`)라서 별도 설치가 필요 없습니다.
- `ddl-auto: create`라서 **서버를 재시작하면 데이터가 초기화**되고 시드 데이터가 다시 들어갑니다.
- H2 콘솔: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/market`, 계정 `sa` / 비밀번호 없음)
  - ※ 파일 모드 H2는 동시 접속이 안 되므로, 서버 실행 중에는 콘솔 페이지로만 접속하세요.

### 테스트 계정

| 아이디 | 비밀번호 | 닉네임 |
|---|---|---|
| user1 | 1234 | 당근이 |
| user2 | 1234 | 이웃사촌 |

물품 시드 5개(카테고리·상태 골고루)가 함께 들어갑니다.

### 채팅 테스트 방법

1:1 채팅이라 브라우저 2개가 필요합니다.

1. 일반 창에서 user1 로그인 → user2의 물품 상세 → "판매자와 채팅하기"
2. **시크릿 창**에서 user2 로그인 → 상단 "채팅" → 같은 방 입장
3. 양쪽에서 실시간으로 메시지가 오가는지 확인

## 화면 흐름

```
물품 목록 (/items)  ←  누구나 구경 가능 (카테고리 필터 + 제목 검색 + 페이징)
 ├─ 물품 상세 (/items/{id})
 │    ├─ [남의 물품 + 로그인] 판매자와 채팅하기 → 채팅방 (/chat/rooms/{id})
 │    └─ [내 물품] 상태 변경 / 수정
 ├─ 판매하기 (/items/new)  ← 로그인 필수, 사진 1장 업로드
 ├─ 내 물품 (/items/my)    ← 상태 변경 (판매중 → 예약중 → 판매완료)
 └─ 채팅 (/chat/rooms)     ← 내 채팅방 목록
```

- 비로그인: 목록·상세 **구경만** 가능. 등록·채팅은 로그인 페이지로 이동.
- 판매완료 물품은 목록에서 **흐리게** 표시.
- 같은 물품 + 같은 두 사람이면 채팅방을 새로 만들지 않고 **기존 방을 재사용**.
- 업로드한 사진은 `uploads/` 폴더에 저장되고 `/uploads/**` URL로 서빙됩니다 (`WebConfig` 참고).

## 프로젝트 구조

```
src/main/java/com/example/market
├── common/
│   ├── config/        SecurityConfig, WebSocketConfig, WebConfig, DataInitializer
│   ├── FileStore      사진 업로드 저장
│   └── GlobalExceptionHandler
├── user/              회원가입·로그인 (폼 + 카카오 자리), Security 연동
├── item/              물품 등록/목록/상세/수정/상태변경
└── chat/              1:1 채팅방 + STOMP 메시지 (메시지 DB 저장)
```

## MariaDB로 전환하기

1. `build.gradle` — `runtimeOnly 'com.h2database:h2'`를 주석 처리하고 아래 주석 해제:
   ```groovy
   runtimeOnly 'org.mariadb.jdbc:mariadb-java-client'
   ```
2. `application.yml` — H2 `datasource` 블록을 주석 처리하고 MariaDB 블록 주석 해제 (URL·계정을 본인 환경에 맞게 수정):
   ```yaml
   datasource:
     url: jdbc:mariadb://localhost:3306/market
     driver-class-name: org.mariadb.jdbc.Driver
     username: test
     password: test
   ```
3. MariaDB에 `market` 데이터베이스를 미리 만들어 두세요 (`CREATE DATABASE market;`).
4. `spring.h2.console` 블록은 지워도 됩니다.

## 카카오 로그인 활성화하기

키가 없어도 폼 로그인으로 완전히 동작합니다. 카카오 버튼은 키가 설정된 경우에만 로그인 화면에 나타납니다.

1. [카카오 개발자 센터](https://developers.kakao.com)에서 앱 생성 → **REST API 키** 확인
2. 카카오 로그인 활성화 + Redirect URI 등록: `http://localhost:8080/login/oauth2/code/kakao`
3. 동의항목에서 **닉네임(profile_nickname)** 설정
4. `.env.example`을 `.env`로 복사하고 키 입력:
   ```
   KAKAO_CLIENT_ID=발급받은_REST_API_키
   KAKAO_CLIENT_SECRET=발급받은_클라이언트_시크릿
   ```
5. 서버 재시작 → 로그인 화면에 "카카오로 로그인" 버튼이 나타납니다.

동작 원리: `spring-dotenv`가 `.env`를 읽어 `application.yml`의 `${KAKAO_CLIENT_ID:placeholder}`에 주입합니다.
`.env`가 없으면 placeholder 기본값으로 부팅되고, 로그인 화면에서 카카오 버튼이 숨겨집니다.

## 채팅·업로드 보안

- 채팅은 거래 당사자(구매자·판매자)만 볼 수 있습니다. 입장 페이지(`ChatController`), 구독(`StompSecurityInterceptor`), 전송(`ChatMessageController`) **세 곳 모두**에서 확인합니다.
- 발신자 이름은 클라이언트 값을 쓰지 않고 로그인 정보로 서버가 채웁니다.
- 물품 사진은 jpg/png/gif/webp만 올릴 수 있습니다. `.html`, `.svg`를 허용하면 그 주소를 여는 순간 스크립트가 실행되기 때문입니다.

## 스펙에서 구현을 단순화한 부분

- **안 읽은 메시지 표시**: 스펙의 "만들다 보면 부딪히는 것들"에만 언급된 항목이라 구현하지 않았습니다. (구현하려면 메시지별 읽음 여부 또는 "마지막으로 읽은 시각"을 저장해야 합니다 — 직접 도전해 보세요.)
- **채팅 입장/퇴장 알림**: 1:1 거래 채팅에서는 소음이라 뺐습니다. 강의 프로젝트(`spring_ssr_security_oauth2_chat`)에는 있습니다.
- **판매완료 → 판매중 되돌리기 허용**: 스펙에 정해진 바가 없어, 판매완료를 실수로 누른 판매자가 되돌릴 수 있도록 의도적으로 허용했습니다.
