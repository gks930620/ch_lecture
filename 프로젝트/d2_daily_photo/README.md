# D-2. 사진 한 장 SNS "하루한장" — CSR 참고 구현

하루에 사진 **한 장**만 올릴 수 있는 미니 SNS입니다.
백엔드는 **REST API만** 제공하고(화면 없음), 프론트는 순수 HTML+JS로 분리되어 있습니다.
`spring_csr_jwt_access_refresh` ~ `spring_csr_final` 강의를 마친 분들을 위한 **모범답안(참고 구현)** 입니다.
먼저 직접 만들어 본 뒤에 비교용으로 열어 보세요.

## 스펙 문서

[구간별 미니 프로젝트 주제 — 구간 D](../../docs/프로젝트주제/index.md)

- 하루에 사진 1장만 업로드 (어기면 400 + **"내일 다시 올릴 수 있어요"**)
- 피드는 최신순 무한 스크롤, 페이지당 10개 고정
- 좋아요 1인 1회(토글), 댓글은 내 것만 삭제
- 에러 응답은 `{code, message}` 로 통일

## 실행법

```bash
# 프로젝트 폴더에서 (별도 DB 설치·.env 없이 바로 실행됨)
gradlew.bat bootRun        # Windows
./gradlew bootRun          # Mac/Linux
```

- 접속: http://localhost:8080 (피드 → 로그인 페이지로 이동)
- DB: H2 파일 모드 — 프로젝트 루트 `./data/photo.mv.db` 에 생성됨
  (학습 재현성을 위해 **매 기동 시 초기화**됩니다. `application.yml` 의 `ddl-auto` 주석 참고)
- H2 콘솔: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/photo`, 사용자 `sa`)
- 업로드된 사진: 프로젝트 루트 `uploads/` 폴더에 저장, `/uploads/파일명` 으로 서빙 (jpg/png/gif/webp만 허용 — `.html`·`.svg`는 열리는 순간 스크립트가 실행될 수 있어 거부)

## 시드 계정 / 데이터

| 아이디 | 비밀번호 | 상태 |
|---|---|---|
| user1 | 1234 | 지난 6일간 매일 1장씩 업로드 (오늘은 아직 안 올림) |
| user2 | 1234 | 지난 6일간 매일 1장씩 업로드 (오늘은 아직 안 올림) |

사진 12장 + 좋아요·댓글 몇 개가 시드로 들어 있어, 로그인 직후 무한 스크롤(10개 + 2개)을 바로 확인할 수 있습니다.
시드 이미지는 실제 파일 대신 `static/images/seedN.svg` 플레이스홀더를 가리킵니다.

## API

| 메서드 | 경로 | 설명 | 인증 |
|---|---|---|---|
| POST | `/api/join` | 회원가입 `{username, password}` | X |
| POST | `/login` | 로그인 → `{access_token, refresh_token}` | X |
| POST | `/api/refresh/reissue` | 토큰 재발급 (Refresh를 `Authorization: Bearer`로, Rotation) | X |
| POST | `/api/logout` | 로그아웃 (Refresh 폐기, `RefreshToken` 헤더) | O |
| GET | `/api/photos?page=0` | 피드 목록 (최신순, 10개 고정, `{content, page, size, hasNext}`) | O |
| POST | `/api/photos` | 사진 업로드 (multipart: `image`, `caption`) — 오늘 이미 올렸으면 **400 + "내일 다시 올릴 수 있어요"** | O |
| POST | `/api/photos/{id}/like` | 좋아요 토글 → `{liked, likeCount}` | O |
| GET | `/api/photos/{id}/comments` | 댓글 목록 | O |
| POST | `/api/photos/{id}/comments` | 댓글 작성 `{content}` | O |
| DELETE | `/api/comments/{id}` | 댓글 삭제 (내 것만 — 아니면 403) | O |
| GET | `/api/my/info` | 내 정보 `{username}` | O |
| GET | `/api/my/photos` | 내가 올린 사진 모아보기 | O |

인증이 필요한 API는 `Authorization: Bearer {access_token}` 헤더를 붙입니다.
로그아웃의 `RefreshToken` 헤더는 `Bearer` 접두어 없이 토큰 값만 보냅니다 — 예: `RefreshToken: eyJhbGciOi...`
에러 응답은 전부 `{"code": "...", "message": "..."}` 형식입니다.

## 이 코드에서 볼 것

- **N+1 안 나게 하는 피드 조회** — `PhotoService.getFeed()` 와 `PhotoRepository`/`PhotoLikeRepository` 의 주석.
  사진 10개의 좋아요 수·내 좋아요 여부·댓글 수를 카드마다 조회하면 30번 쿼리가 나가지만,
  여기서는 `IN + GROUP BY` 로 묶어 **페이지 크기와 무관하게 쿼리 4번 고정**입니다. 콘솔 SQL 로그로 직접 세어 보세요.
- **하루 1장 규칙** — `PhotoService.upload()`: "오늘 0시 ~ 내일 0시" 범위로 exists 조회.
- **좋아요 중복 방지** — `PhotoService.toggleLike()` + `(user_id, photo_id)` 유니크 제약으로 1인 1회를 보장합니다.
  토글 자체는 멱등이 아닙니다(두 번 보내면 취소됨). 멱등하게 만들려면 등록(PUT)/취소(DELETE)로 API를 나누면 됩니다.
- **JWT Access/Refresh 재발급** — `spring_csr_jwt_access_refresh` 강의 그대로 (Rotation 포함).
  프론트 쪽 짝은 `static/js/api.js` 의 `apiFetch()` — 401이면 재발급 후 딱 한 번 재시도. 여러 요청이 동시에 만료를 만나도 `reissueOnce()`가 재발급을 한 번만 실행한다.
- **무한 스크롤** — `static/index.html` 의 `IntersectionObserver` + `hasNext`.
- **서버 검증의 원칙** — 댓글 삭제 버튼은 프론트가 숨기지만, 최종 검증은 서버(`CommentService.delete`)가 합니다.

## 전환/확장하려면

- **소셜 로그인 붙이기 (선택 — 도전 과제)**: 이 구현에는 OAuth2 코드가 없고 `.env.example` 에 키 자리만 있습니다.
  `spring_csr_jwt_oauth2` / `spring_csr_final` 강의의 카카오 로그인 코드를 그대로 얹으면 됩니다
  (`build.gradle` 에 `spring-boot-starter-oauth2-client` 추가 + `application.yml` 에 registration 설정).
- **데이터 유지 모드로 전환**: `application.yml` 에서 `ddl-auto: update`, `sql.init.mode: never` 로 바꾸면
  재시작해도 데이터가 유지됩니다 (H2 파일 모드라 파일은 이미 남아 있음).
- **운영 DB(MariaDB) 전환**: 네 곳을 바꿉니다.
  1. `build.gradle` — `runtimeOnly 'com.h2database:h2'` 를 `runtimeOnly 'org.mariadb.jdbc:mariadb-java-client'` 로 교체
  2. MariaDB에 데이터베이스 생성: `CREATE DATABASE daily_photo;`
  3. `application.yml` — `datasource` 교체 (`h2.console` 블록은 지워도 됩니다)
     ```yaml
     datasource:
       url: jdbc:mariadb://localhost:3306/daily_photo
       driver-class-name: org.mariadb.jdbc.Driver
       username: root
       password: 비밀번호
     ```
  4. `data.sql` — H2 전용 문법을 MariaDB 문법으로 변경
     - `DATEADD('DAY', -6, CURRENT_TIMESTAMP)` → `DATE_SUB(NOW(), INTERVAL 6 DAY)` (숫자는 각 줄에 맞게)
     - `ALTER TABLE user_entity ALTER COLUMN id RESTART WITH 100;` → `ALTER TABLE user_entity AUTO_INCREMENT = 100;` (나머지 3개 테이블도 동일)
- **배포(Docker/Railway)**: `spring_csr_final` 강의의 배포 문서를 참고하세요.
