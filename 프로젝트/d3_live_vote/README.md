# D-3. 실시간 투표 서비스 "번개투표" ⚡

질문 하나 + 보기 2~5개짜리 투표를 만들어 링크로 공유하고,
**로그인 없이** 참여하면 결과 막대그래프가 **새로고침 없이 실시간으로** 움직이는 서비스입니다.
채팅 강의에서 배운 WebSocket/STOMP를 **채팅이 아닌 실시간 집계 브로드캐스트**에 응용하는 게 핵심입니다.

- 스펙 문서: [구간별 미니 프로젝트 주제 — 구간 D](../../docs/프로젝트주제/index.md)
- 참고한 강의 코드: `spring_csr_jwt_access_refresh`(JWT 구조), `spring_csr_chat`(STOMP 설정·JS 연결)

## 실행법

```
# Windows
gradlew.bat bootRun

# macOS / Linux
./gradlew bootRun
```

- 브라우저에서 http://localhost:8080 접속.
- DB는 **H2 파일 모드**(`./data/vote.mv.db`)라서 따로 설치할 게 없고, 서버를 껐다 켜도 데이터가 남습니다.
  (`data/` 폴더는 `.gitignore` 대상. 초기화하고 싶으면 서버 끄고 `data/` 폴더를 지우면 됩니다)
- JWT 시크릿은 개발용 기본값이 들어 있어 **클론 직후 바로 실행됩니다.**
  실서비스라면 `application.yml`의 기본값을 지우고 환경변수 `JWT_SECRET_KEY`로 주입해야 합니다.
- 포트가 겹치면 `application.yml`의 `server.port`를 바꾸거나 `SERVER_PORT` 환경변수로 실행하세요.

## 시드 계정 / 샘플 데이터 (data.sql)

| 항목 | 값 |
|---|---|
| 회원 | `user1` / `1234` |
| 샘플 투표 | "점심 뭐 먹을까요?" — 코드 `demo01` → http://localhost:8080/vote.html?code=demo01 |

## 화면

| 파일 | 화면 |
|---|---|
| `index.html` | 홈 (코드로 참여하기 포함) |
| `login.html` | 로그인 / 회원가입 |
| `create.html` | 투표 만들기 (보기 2~5개 동적 추가) → 공유 링크 + 복사 버튼 |
| `vote.html?code=…` | 참여 + 실시간 결과 막대그래프 (비로그인 가능) |
| `my.html` | 내가 만든 투표 목록 + 마감 버튼 |

## API

| 메서드 | URL | 인증 | 설명 |
|---|---|---|---|
| POST | `/api/join` | X | 회원가입 `{username, password}` |
| POST | `/login` | X | 로그인 → `{access_token, refresh_token}` (JwtLoginFilter) |
| POST | `/api/refresh/reissue` | Refresh 토큰 | Access/Refresh 재발급 (Rotation) |
| POST | `/api/logout` | O + `RefreshToken` 헤더 | Refresh 토큰 폐기 |
| POST | `/api/votes` | O | 투표 생성 `{question, options:[2~5개]}` |
| GET | `/api/votes/{key}` | X | 투표 조회 + 현재 집계. `key`는 id 또는 짧은 코드 |
| POST | `/api/votes/{id}/ballots` | X | 참여 `{optionId, voterUuid}` — 성공 시 `/topic/vote/{id}` 브로드캐스트 |
| POST | `/api/votes/{id}/close` | O (만든 사람만) | 마감 — 마감 후 참여 API는 400 `VOTE_CLOSED` |
| GET | `/api/my/votes` | O | 내가 만든 투표 목록 |
| WS | `/ws-vote` (SockJS) → 구독 `/topic/vote/{id}` | X | 참여/마감 때마다 최신 집계(JSON) 수신 |

- 인증: `Authorization: Bearer {access_token}` 헤더.
- 에러 응답은 전부 `{ "code": "...", "message": "..." }` 형식으로 통일.
  (예: `ALREADY_VOTED` 409, `VOTE_CLOSED` 400, `NOT_OWNER` 403, `TOKEN_EXPIRED` 401)

## REST + WebSocket 혼합 설계 (이 프로젝트의 핵심 패턴)

1. **새로 접속한 사람**은 `GET /api/votes/{key}` 로 "현재까지의 집계"를 받아 먼저 그린다.
2. 그 다음 `/topic/vote/{id}` 를 **구독**한다.
3. 누군가 참여/마감하면 서버가 그 채널로 **최신 집계 전체**를 브로드캐스트한다 → 받은 쪽은 다시 그리기만 한다.

WebSocket 구독은 "구독한 이후의 일"만 알려주기 때문에, 초기 상태는 반드시 REST가 담당해야 합니다.
연결이 끊기면 3초 뒤 다시 연결하고, 구독한 직후 REST로 집계를 한 번 더 받아 끊긴 동안의 변화를 메웁니다.
채팅과 달리 클라이언트가 STOMP로 보내는 건 없습니다 — 참여(쓰기)는 검증·저장이 필요해서 REST POST로 받습니다.

## 비로그인 중복 방지의 한계 (스펙의 배움 포인트)

"1인(브라우저) 1회"를 이렇게 구현했습니다.

- 브라우저가 처음 접속할 때 스스로 uuid를 만들어 `localStorage`에 저장하고, 참여할 때 함께 보낸다.
- 서버는 `ballot` 테이블의 **(vote_id, voter_uuid) 유니크 제약**으로 두 번째 참여를 409로 거절한다.
- 동시에 두 번 눌러도 최종적으로는 DB 유니크 제약이 막는다 (조회 검사만으로는 동시 요청을 못 막는다).

**하지만 완벽한 중복 방지는 불가능합니다.**
localStorage를 지우면, 시크릿 창을 열면, 다른 브라우저/기기를 쓰면 uuid가 새로 생겨 또 투표할 수 있습니다.
IP 기준도 공용 와이파이(같은 IP 다수)와 통신사 IP 변경 때문에 정확하지 않습니다.
비로그인 상태에서 "사람"을 확실히 식별할 방법은 없고, 엄격하게 막으려면 결국 로그인(회원 id 기준)이 필요합니다.
이 서비스는 "가볍게 공유하는 투표"라서 **브라우저당 1회 수준의 방지**를 선택한 것입니다.

## 소셜 로그인 붙이기 (자리만 마련해 둠)

소셜 로그인은 구간 D의 **선택(도전 과제)** 입니다. 이 참고 구현에는 **코드가 들어 있지 않고**, `.env.example`에 키 자리만 있습니다.
`spring_csr_jwt_oauth2` / `spring_csr_final` 강의의 카카오 로그인 코드를 그대로 얹으면 됩니다
(`build.gradle`에 `spring-boot-starter-oauth2-client` 추가 + `application.yml`에 registration 설정).

## 배포 시 wss 주의점

- 배포된 사이트는 보통 https인데, https 페이지에서는 보안 정책상 `ws://`(비암호화 WebSocket) 연결이 차단됩니다.
  → WebSocket도 암호화된 **wss://** 를 써야 합니다.
- 이 프로젝트는 SockJS 연결을 `new SockJS("/ws-vote")` 처럼 **상대 경로**로 만들기 때문에,
  페이지가 https면 자동으로 wss로 연결됩니다. 주소를 `http://…` 로 하드코딩하지 않는 게 포인트입니다.
- Railway 같은 프록시 뒤에 배포하면 프록시가 WebSocket 업그레이드를 지원해야 합니다(Railway는 기본 지원).
  nginx를 직접 쓴다면 `Upgrade`/`Connection` 헤더 전달 설정이 필요합니다.
- "로컬에선 되는데 배포하면 WebSocket이 안 된다"면 십중팔구 ws/wss 혼용이나 프록시 설정 문제입니다.
