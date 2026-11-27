---
layout: default
title: spring_csr_jwt_access_refresh
---

# spring_csr_jwt_access_refresh

원본 프로젝트 폴더 구조를 반영한 설명 문서 목록입니다.

## 실행 전제 (클론 직후 처음 돌릴 때)

1. **환경변수** — 프로젝트 루트 `spring_csr_jwt_access_refresh/`의 `.env.example`을 `.env`로 복사하고 `JWT_SECRET_KEY`를 채웁니다.

   ```powershell
   Copy-Item .env.example .env   # bash: cp .env.example .env
   ```

   `.env`는 `.gitignore` 대상이라 저장소에 없습니다. 채우지 않으면 `application.yml`의
   `jwt.secret: ${JWT_SECRET_KEY}`가 해석되지 않아 **`Could not resolve placeholder 'JWT_SECRET_KEY'`** 오류로 기동이 실패합니다.
   HS256 서명 때문에 **32자 이상**이어야 합니다(짧으면 `WeakKeyException`).
   (`.env` 파일 자체가 없어도 기동은 시도됩니다 — `Dotenv.configure().ignoreIfMissing()`)

2. **DB** — H2 인메모리(`jdbc:h2:mem:security`)라 따로 설치할 DB가 없습니다. `ddl-auto: create`이므로 재기동하면 데이터는 초기화됩니다.
   브라우저에서 `http://localhost:8080/h2-console` 로 확인할 수 있습니다(JDBC URL `jdbc:h2:mem:security`, 사용자 `sa`, 비밀번호 없음).

3. **포트** — 8080으로 뜹니다. 이미 쓰는 중이면 `application.yml`에 `server.port`를 추가해 바꿉니다.

4. **실행** — `./gradlew bootRun` (Windows: `.\gradlew.bat bootRun`)
   화면(HTML)이 없는 **API 전용** 프로젝트라 브라우저 대신 Postman/curl로 확인합니다.
   초기 계정도 없으므로 `POST /api/join` 으로 회원가입한 뒤 `POST /login` 으로 토큰을 받습니다.

## 문서 목록

- [`jwt 토큰 설명.md`](<jwt 토큰 설명.md>)
- [`시크릿키와_해시_HMAC_이해하기.md`](<시크릿키와_해시_HMAC_이해하기.md>) — JWT 시크릿 키의 base64, 해시 vs HMAC 개념 정리
- [`나만의참고.md`](<나만의참고.md>)
