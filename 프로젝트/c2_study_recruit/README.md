# C-2. 스터디 모집 서비스 "모여라 스터디"

구간 C 미니 프로젝트 **C-2**의 참고 구현(모범답안)입니다.
스터디 모집글을 올리고, 신청 → 모임장 승인/거절을 거쳐, 승인된 참여자끼리 단체 채팅을 합니다.

- 스택: Spring Boot 3.4 SSR(Thymeleaf) + JPA(H2) + Spring Security(세션 로그인) + WebSocket(STOMP)
- 스펙 문서: [구간별 미니 프로젝트 주제 — 구간 C](../../docs/프로젝트주제/index.md)

## 실행법

별도 DB 설치가 필요 없습니다(H2 파일 모드). 클론 후 바로 실행됩니다.

```bash
# Windows
gradlew.bat bootRun

# macOS/Linux
./gradlew bootRun
```

- 접속: http://localhost:8080
- H2 콘솔: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/study`, 계정 `sa` / 비밀번호 없음)
- `ddl-auto: create`라서 **서버를 재시작하면 데이터가 초기화**되고 시드 데이터가 다시 들어갑니다(개발용 설정).

### 테스트 계정 (data.sql 시드)

| 아이디 | 비밀번호 | 닉네임 | 시드 상황 |
|---|---|---|---|
| user1 | 1234 | 김스터디 | "자바 기초 완주 스터디" 모임장 |
| user2 | 1234 | 이코딩 | user1 스터디에 **승인됨**(채팅 가능), "스프링 부트 사이드 프로젝트" 모임장 |
| user3 | 1234 | 박자바 | user1 스터디에 **대기중**, 마감 지난 "CS 면접 준비 모임" 모임장 |

시드 모집글 3개: 여유 있는 글 / 마감임박(D-2) 글 / 마감일이 지난 글(→ 목록에서 "모집마감" 표시).

## 핵심 흐름

```
모집글 작성(주제·정원 2~10명·마감일, Validation)
  → 다른 회원이 신청 (상태: 대기중)
  → 모임장이 신청자 관리 화면에서 승인/거절
  → 승인되면 참여자 → 스터디 채팅방 입장 가능 (모임장 + 승인된 참여자만, 서버에서 검증)
```

서버에서 지키는 규칙(버튼 숨김/비활성화는 안내일 뿐, 실제 검증은 전부 서버):

- 모임장은 자기 스터디에 신청 불가
- 마감일이 지나면 신청 불가 (목록·상세에 "모집마감" 표시)
- 정원이 차면 신청 버튼 비활성화 + 서버에서도 거부
- 승인 시점에 정원 **재확인** — 그래도 완전 동시 요청은 뚫릴 수 있다는 주석 포함 (`StudyService.approve()`, 동시성 문제의 첫 체감 지점)
- 수정/삭제/신청자 관리/승인/거절은 모임장만
- 채팅방은 페이지 진입(`StudyChatController`), 구독(`StompSecurityInterceptor`), 메시지 전송(`ChatMessageController`) 세 곳에서 자격 검증 — 전송만 막으면 대화를 엿보는 것은 못 막는다

### 스펙에 없어서 이 구현이 정한 것

- **정원은 모임장을 포함한 총 인원**입니다. (정원 4명 = 모임장 1 + 승인 참여자 3)
- 거절된 사람의 재신청은 막았습니다(중복 신청 불가를 단순하게 적용).
- 모집글 목록·상세는 비로그인도 볼 수 있고, 작성·신청부터 로그인이 필요합니다.

## 소셜 로그인 (선택)

`.env` 없이도 폼 로그인으로 완전히 동작합니다. 카카오/구글 로그인을 붙이려면
`.env.example`을 복사해 `.env`를 만들고 키를 채우세요. (`application.yml`의
`${KAKAO_CLIENT_ID:기본값}` 형태 덕분에 키가 없어도 부팅에는 문제가 없습니다.)

## MariaDB로 전환하기

1. `application.yml`의 datasource를 아래로 교체 (mariadb 드라이버는 이미 의존성에 있음):

```yaml
  datasource:
    url: jdbc:mariadb://localhost:3306/study
    driver-class-name: org.mariadb.jdbc.Driver
    username: 계정
    password: 비밀번호
```

2. `h2.console` 설정 블록은 삭제(또는 무시)해도 됩니다.
3. `data.sql`의 H2 날짜 함수를 MariaDB 문법으로 변경:
   - `DATEADD('DAY', 2, CURRENT_DATE)` → `DATE_ADD(CURDATE(), INTERVAL 2 DAY)`
   - `DATEADD('DAY', -1, CURRENT_DATE)` → `DATE_SUB(CURDATE(), INTERVAL 1 DAY)`

## 프로젝트 구조

```
src/main/java/com/moyeora
├── MoyeoraApplication.java
├── HomeController.java              # "/" → 모집글 목록으로 redirect
├── common/config
│   ├── SecurityConfig.java          # URL 접근 정책, 폼 로그인 + OAuth2
│   ├── WebSocketConfig.java         # STOMP (/ws-stomp, /sub, /pub)
│   └── DataInitializer.java         # 시드 비밀번호 BCrypt 인코딩
├── user                             # 회원 + 로그인 (폼/OAuth2)
├── study                            # 모집글 CRUD + 신청/승인/거절 (핵심 도메인)
│   ├── StudyEntity.java             #   모집글 (주제/정원/마감일)
│   ├── StudyApplicationEntity.java  #   신청 (대기중/승인됨/거절됨 상태)
│   └── StudyService.java            #   모든 비즈니스 규칙 검증
└── chat                             # 스터디별 단체 채팅 (STOMP)
```
