# D-1. 미니 굿즈 쇼핑몰 "개발자 굿즈샵" — 참고 구현

[구간별 미니 프로젝트 주제 D-1](../../docs/프로젝트주제/index.md) 의 참고 구현(모범답안)입니다.
구간 B-1 문구점 장바구니(localStorage)의 "진짜" 버전 — 같은 화면 구성을 이번엔 **REST API + JWT** 로 만듭니다.

- 백엔드: Spring Boot 3.3 REST API (화면 없음, JSON만 응답)
- 프론트: 순수 HTML + JS (`src/main/resources/static/`) — fetch로 API 호출
- 인증: JWT Access/Refresh 토큰. **httpOnly 쿠키** 방식 (spring_csr_final 강의와 동일)
- DB: H2 파일 모드 (`./data/shop`) — 별도 DB 설치 없이 클론 직후 바로 실행

## 실행법

```bash
# Windows
gradlew.bat bootRun

# macOS / Linux
./gradlew bootRun
```

실행 후 브라우저에서 **http://localhost:8080** 접속.
(`.env` 파일은 없어도 됩니다. JWT 키는 데모용 기본값이 들어 있고, `.env.example`을 복사해 덮어쓸 수 있습니다.)

> 실행할 때마다 테이블을 새로 만들고(`ddl-auto: create`) `data.sql`로 시드 데이터를 다시 넣습니다.
> H2 콘솔: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/shop`, 사용자 `sa`, 비밀번호 없음)

## 테스트 계정 (data.sql 시드)

| 계정 | 비밀번호 | 권한 |
|---|---|---|
| `user1` | `1234` | ROLE_USER (일반 회원) |
| `admin` | `1234` | ROLE_USER, ROLE_ADMIN (관리자) |

상품은 스펙 그대로 6종 고정, 각 초기 재고 10개:
개발자 스티커팩 4,000원 · 키캡 세트 18,000원 · 텀블러 15,000원 · 후드티 39,000원 · 무드등 22,000원 · 데스크매트 25,000원

## API 목록

| 메서드 | URL | 인증 | 설명 |
|---|---|---|---|
| GET | `/api/products` | 공개 | 상품 목록 |
| GET | `/api/products/{id}` | 공개 | 상품 상세 |
| POST | `/api/users` | 공개 | 회원가입 `{username, password}` — 아이디는 영문/숫자 3~20자만 허용 |
| POST | `/login` | 공개 | 로그인 (JwtLoginFilter). 성공 시 토큰을 httpOnly 쿠키로 발급 |
| POST | `/api/tokens/refresh` | 공개* | Refresh 쿠키로 Access/Refresh 재발급 (Rotation) |
| POST | `/api/logout` | 공개* | Refresh 토큰 DB 폐기 + 쿠키 삭제 |
| GET | `/api/users/me` | 필요 | 내 정보 (프론트 헤더의 로그인 상태 표시용) |
| GET | `/api/cart` | 필요 | 내 장바구니 |
| POST | `/api/cart` | 필요 | 담기 `{productId, quantity}` — 같은 상품이면 수량 + |
| PATCH | `/api/cart/{cartItemId}` | 필요 | 수량 변경 `{quantity}` (1 이상) |
| DELETE | `/api/cart/{cartItemId}` | 필요 | 항목 삭제 |
| POST | `/api/orders` | 필요 | 주문 생성 (장바구니 전체 → 재고 차감 + 주문번호 발급 + 장바구니 비움) |
| GET | `/api/orders/my` | 필요 | 내 주문 내역 |
| PATCH | `/api/admin/products/{id}/stock` | ADMIN | 상품 재고 수정 `{stock}` |
| GET | `/api/admin/orders` | ADMIN | 전체 주문 조회 |

\* 쿠키의 Refresh 토큰으로 동작하므로 URL 자체는 permitAll.

### 에러 응답 형식 (전부 통일)

```json
{ "code": "OUT_OF_STOCK", "message": "텀블러의 재고가 부족합니다. (남은 재고: 3개)" }
```

| 상황 | HTTP | code |
|---|---|---|
| 비로그인으로 보호 API 호출 | 401 | `UNAUTHORIZED` |
| Access Token 만료 | 401 | `TOKEN_EXPIRED` |
| 로그인 실패 (아이디/비번 틀림) | 401 | `LOGIN_FAILED` |
| Refresh 토큰 없음/폐기/만료 | 401 | `TOKEN_REQUIRED` / `TOKEN_DISCARDED` / `TOKEN_EXPIRED` |
| 권한 없음 (일반 회원 → 관리자 API) | 403 | `FORBIDDEN` |
| 없는 상품 / 없는 장바구니 항목 | 404 | `PRODUCT_NOT_FOUND` / `CART_ITEM_NOT_FOUND` |
| 재고 부족 | 409 | `OUT_OF_STOCK` |
| 중복 아이디 | 409 | `DUPLICATE_USERNAME` |
| 빈 장바구니로 주문 | 400 | `CART_EMPTY` |
| 입력값 검증 실패 (아이디에 영문/숫자 외 문자 포함 등) | 400 | `VALIDATION_ERROR` |
| 지원하지 않는 HTTP 메서드 | 405 | `METHOD_NOT_ALLOWED` |

비즈니스 예외는 `ShopException` 하나로 던지고 `GlobalExceptionHandler`(@RestControllerAdvice)가 받아 통일 형식으로 응답합니다.
Security 구간(401/403)은 필터 체인에서 발생하므로 `SecurityConfig`의 entryPoint/accessDeniedHandler가 같은 형식으로 응답합니다.

## 화면 흐름 (프론트: `src/main/resources/static/`)

```
index.html (상품 목록, 공개)
 ├─ product.html?id=N (상세 → 수량 선택 → 장바구니 담기)
 ├─ login.html / join.html
 ├─ cart.html (수량 +/− · 삭제 · 합계 → 주문하기)
 │    └─ 주문 성공 → orders.html (내 주문 내역, 주문번호 표시)
 └─ admin.html (관리자만: 재고 수정 + 전체 주문 목록)
```

- `js/api.js` — **fetch 래퍼**. 401 + `{code: "TOKEN_EXPIRED"}` 응답이면 `/api/tokens/refresh`로 재발급 후 원래 요청을 1회 재시도합니다. 재발급 흐름을 눈으로 보려면 `application.yml`의 `expiration_access`를 `30000`(30초)으로 줄이고, 로그인 → 30초 뒤 장바구니를 눌러 보세요 (네트워크 탭에서 401 → refresh → 재시도가 보입니다).
- `js/common.js` — 공통 헤더 렌더링. 토큰이 httpOnly 쿠키라 JS로 읽을 수 없으므로, 로그인 여부는 `/api/users/me`를 호출해서 판단합니다.

### 토큰을 어디에 두는가 (스펙의 "부딪히는 것" 답)

이 구현은 spring_csr_final 강의와 같은 **httpOnly 쿠키** 방식입니다.

| 보관 위치 | 위험 | 비고 |
|---|---|---|
| localStorage | XSS에 뚫리면 토큰을 통째로 도난 | JS로 자유롭게 읽고 헤더에 붙일 수 있어 구현은 쉬움 |
| httpOnly 쿠키 | CSRF 위험 (자동 전송되므로) | JS로 못 읽어 XSS 도난 방지. SameSite=Lax로 CSRF 완화 |

둘 다 위험이 "다를" 뿐 완벽하지 않다는 것 자체가 배울 점입니다.

### 재고 동시 차감의 한계 (스펙의 "부딪히는 것" 답)

`OrderService.createOrder()`는 강의에서 배운 범위로 처리합니다: **재고 확인 후 차감 + `@Transactional`**.
중간에 재고 부족 예외가 나면 전체 롤백되어 일부만 차감되는 일은 없습니다.
하지만 두 요청이 거의 동시에 들어오면 둘 다 "확인" 시점엔 재고가 남아 있어 재고가 음수가 될 수 있습니다 (주문 버튼 연타, 동시 주문).

**확장 아이디어** (강의 범위 밖 — 관심 있으면 찾아볼 것):
- 낙관적 락: `@Version` 컬럼을 두고 충돌 시 재시도
- 비관적 락: `SELECT ... FOR UPDATE` (`@Lock(PESSIMISTIC_WRITE)`)
- DB 제약: `CHECK (stock >= 0)` + 차감을 `UPDATE ... SET stock = stock - ? WHERE stock >= ?` 한 방 쿼리로
- 프론트: 주문 버튼 연타 방지 (요청 중 버튼 disabled)

## MariaDB로 전환하기

1. `build.gradle` — H2 대신 MariaDB 드라이버 사용:
   ```gradle
   // runtimeOnly 'com.h2database:h2'
   runtimeOnly 'org.mariadb.jdbc:mariadb-java-client'
   ```
2. MariaDB에 데이터베이스 생성: `CREATE DATABASE goods_shop;`
3. `application.yml`의 datasource를 교체 (주석으로 넣어 둔 MariaDB 블록 참고):
   ```yaml
   spring:
     datasource:
       url: jdbc:mariadb://localhost:3306/goods_shop
       driver-class-name: org.mariadb.jdbc.Driver
       username: root
       password: 비밀번호
   ```
4. `data.sql` 맨 아래의 `ALTER TABLE ... RESTART WITH` 두 줄은 H2 문법이므로 MariaDB 문법으로 교체:
   ```sql
   ALTER TABLE users AUTO_INCREMENT = 100;
   ALTER TABLE products AUTO_INCREMENT = 100;
   ```
5. `h2.console` 설정은 지워도 됩니다. `ddl-auto: create`는 실행마다 데이터를 날리므로, 계속 쓸 DB라면 `update`로 바꾸세요 (이때 `data.sql` 중복 실행을 막으려면 `sql.init.mode: never`로).

## 소셜 로그인 붙이기 (.env 자리만 마련해 둠)

소셜 로그인은 구간 D의 **선택(도전 과제)** 이라 이 참고 구현에는 코드가 없고, 일반 로그인만으로 완전히 동작합니다. 소셜 로그인을 추가하려면:

1. `build.gradle`에서 `spring-boot-starter-oauth2-client` 주석 해제
2. `.env.example`을 `.env`로 복사하고 카카오/구글 키 입력
3. `application.yml`에 `spring.security.oauth2.client` 설정 추가 — **spring_csr_jwt_oauth2 / spring_csr_final 강의 프로젝트의 application.yml과 `CustomOAuth2UserService`, `OAuth2LoginSuccessHandler`(로그인 성공 시 JWT 쿠키 발급) 코드를 참고**해 같은 방식으로 붙이면 됩니다.

## 프로젝트 구조

```
src/main/java/com/shop/goods/
 ├─ common/     ErrorResponse({code,message}) · ShopException · GlobalExceptionHandler
 ├─ jwt/        JwtUtil · SecurityConfig · 로그인/토큰검증 필터 · 재발급/로그아웃 · 회원
 ├─ product/    상품 목록/상세 (공개)
 ├─ cart/       장바구니 CRUD (서버 저장, 인증 필요)
 ├─ order/      주문 생성(재고 차감·주문번호)/내 주문 내역
 └─ admin/      관리자: 재고 수정 · 전체 주문 조회 (ROLE_ADMIN)
src/main/resources/
 ├─ static/     프론트 (순수 HTML+JS: index/product/cart/orders/login/join/admin)
 ├─ application.yml
 └─ data.sql    시드 (굿즈 6종 · user1 · admin)
```
