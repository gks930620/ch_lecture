# C-3. 학원 강의실 예약 시스템 (참고 구현)

[프로젝트 주제 스펙](../../docs/프로젝트주제/index.md)의 **구간 C — C-3** 을 Spring Boot SSR로 구현한 참고용 모범답안입니다.
대상: `spring_ssr` ~ `spring_ssr_security` 강의를 마친 분.

- 강의실 3개(A/B/C) 고정, 예약은 09:00~22:00 사이 1시간 단위
- 역할(ROLE) 2개: 학생(`ROLE_STUDENT`) / 관리자(`ROLE_ADMIN`)
- **핵심 학습 포인트: "버튼을 숨기는 것(프론트)"과 "서버에서 막는 것"의 차이**
  - 화면에서 버튼을 숨겨도, 주소창·개발자 도구·curl로 요청을 직접 보내면 뚫립니다.
  - 그래서 모든 규칙은 서버에서 다시 검증합니다. 코드에서 `[버튼 숨김]`, `[검증 N]` 주석을 찾아보세요.

## 실행 방법

별도 DB 설치가 필요 없습니다 (H2 파일 모드).

```bash
# Windows
gradlew.bat bootRun

# macOS / Linux
./gradlew bootRun
```

브라우저에서 http://localhost:8080 접속.

- DB 파일은 `./data/reservation.mv.db`에 생성됩니다.
- `ddl-auto: create`라서 서버를 재시작하면 데이터가 초기화되고 시드 데이터가 다시 들어갑니다(학습용).
- H2 콘솔: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/reservation`, 사용자 `sa`, 비밀번호 없음)

## 초기 계정 (비밀번호 모두 `1234`)

| 아이디 | 역할 | 비고 |
|---|---|---|
| `user1` | 학생 (ROLE_STUDENT) | 오늘 A강의실 10~12시 예약됨 (하루 2시간 한도 도달 상태) |
| `user2` | 학생 (ROLE_STUDENT) | 오늘 B강의실 14시 예약됨 |
| `admin` | 관리자 (ROLE_ADMIN) | /admin 접근 가능, 예약 시간 제한 없음 |

회원가입으로 만든 계정은 무조건 학생(ROLE_STUDENT)입니다. 관리자는 시드 데이터로만 만듭니다.

## 화면 흐름

```
/ (예약 그리드) ── 날짜 선택 → 강의실(3) × 시간(13칸) 표
 │    ├─ 예약된 칸: 예약자 이름 일부 표시 (내 예약은 강조)
 │    ├─ 지난 칸: 버튼 없음 (서버에서도 재검증)
 │    └─ 빈 칸: [예약] 버튼 → POST /reservations
 ├─ /login, /signup     로그인 / 회원가입(학생으로 가입)
 ├─ /my                 내 예약 목록 + 취소 (로그인 필요)
 └─ /admin              전체 예약 조회 + 강제 취소 (ROLE_ADMIN만)
```

## 서버 검증 규칙 (ReservationService)

1. 강의실은 A/B/C, 시간은 9~21시 시작만 허용 (파라미터 조작 방어)
2. 지난 시간 예약 불가
3. 학생은 하루 최대 2시간 (관리자는 제한 없음)
4. 같은 강의실·같은 날짜·같은 시간 중복 예약 불가
   - 사전 조회(`existsBy...`)로 친절한 메시지 + **DB 유니크 제약**이 동시 요청까지 차단
5. 예약 취소는 본인 것만 (관리자는 `/admin`에서 누구 것이든 강제 취소)

관리자 화면은 **URL 보호**(SecurityConfig의 `/admin/**` → `hasRole("ADMIN")`)와
**메서드 보호**(AdminController의 `@PreAuthorize("hasRole('ADMIN')")`) 두 겹으로 막습니다.

## 스펙에서 벗어난 부분

- **소셜 로그인 미구현**: 구간 C 공통 조건은 "소셜 로그인 1개 이상"이지만 C-3에서는 선택(도전 과제)이라, 의도적으로 뺐습니다.
  이 주제의 핵심인 ROLE 기반 인가와 서버 사이드 검증에 집중하기 위해 폼 로그인만 사용합니다.
  소셜 로그인(OAuth2)이 필요하면 C-1(카카오) / C-2(카카오+구글) 참고 구현을 보세요.

## MariaDB로 전환하기

수업에서 쓰던 MariaDB로 바꾸려면 두 곳만 수정하면 됩니다.

1) `build.gradle` — 드라이버 교체

```gradle
// runtimeOnly 'com.h2database:h2'                    // ← 주석 처리
runtimeOnly 'org.mariadb.jdbc:mariadb-java-client'   // ← 주석 해제
```

2) `src/main/resources/application.yml` — datasource 교체 (H2 콘솔 설정 `spring.h2` 블록은 삭제)

```yaml
spring:
  datasource:
    url: jdbc:mariadb://localhost:3306/reservation   # 포트·DB명은 본인 환경에 맞게
    driver-class-name: org.mariadb.jdbc.Driver
    username: test
    password: test
```

MariaDB에 `CREATE DATABASE reservation;` 을 미리 만들어 두세요.
JPA 엔티티와 data.sql은 그대로 동작합니다.
