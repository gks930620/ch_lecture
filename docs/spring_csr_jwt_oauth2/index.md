---
layout: default
title: spring_csr_jwt_oauth2
---

# spring_csr_jwt_oauth2

원본 프로젝트 폴더 구조를 반영한 설명 문서 목록입니다.

## 실행 전제 (클론 직후 처음 돌릴 때)

1. **환경변수** — 프로젝트 루트 `spring_csr_jwt_oauth2/`의 `.env.example`을 `.env`로 복사하고 값을 채웁니다.

   ```powershell
   Copy-Item .env.example .env   # bash: cp .env.example .env
   ```

   `.env`는 `.gitignore` 대상이라 저장소에 없습니다. `JWT_SECRET_KEY`, `KAKAO_CLIENT_ID`,
   `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`가 비어 있으면 **`Could not resolve placeholder '...'`** 오류로 기동이 실패합니다.
   `JWT_SECRET_KEY`는 HS256 서명 때문에 **32자 이상**이어야 합니다(짧으면 `WeakKeyException`).
   소셜 로그인을 실습하지 않을 거라면 OAuth2 키는 아무 문자열이라도 채워 두면 기동은 됩니다(로그인 시도만 실패).
   (`.env` 파일 자체가 없어도 기동은 시도됩니다 — `Dotenv.configure().ignoreIfMissing()`)

2. **DB** — H2 인메모리(`jdbc:h2:mem:security`)라 따로 설치할 DB가 없습니다. `ddl-auto: create`이므로 재기동하면 데이터는 초기화됩니다.
   브라우저에서 `http://localhost:8080/h2-console` 로 확인할 수 있습니다(JDBC URL `jdbc:h2:mem:security`, 사용자 `sa`, 비밀번호 없음).

3. **포트** — 8080으로 뜹니다. `redirect-uri`가 `http://localhost:8080/...`로 고정돼 있어서,
   포트를 바꾸면 `application.yml`의 `redirect-uri`와 카카오/구글 콘솔의 Redirect URI도 함께 바꿔야 합니다.

4. **실행** — `./gradlew bootRun` (Windows: `.\gradlew.bat bootRun`)
   화면(HTML)이 없는 **API 전용** 프로젝트입니다. 일반 로그인은 `POST /api/join` → `POST /login`,
   소셜 로그인은 브라우저에서 `http://localhost:8080/custom-oauth2/login/kakao`(또는 `/google`)로 시작합니다. (응답에 나온 URL도 **같은 브라우저**에서 열어야 합니다)

## 문서 목록

- [`jwt_oauth2설명.md`](jwt_oauth2설명.md)
- [`나만의참고.md`](나만의참고.md)
