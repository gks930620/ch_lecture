---
layout: default
title: spring_csr_chat
---

# spring_csr_chat

원본 프로젝트 폴더 구조를 반영한 설명 문서 목록입니다.

## 실행 전제 (클론 직후 처음 돌릴 때)

1. **환경변수** — 프로젝트 루트 `spring_csr_chat/`의 `.env.example`을 `.env`로 복사하고 `JWT_SECRET_KEY`를 채웁니다.

   ```powershell
   Copy-Item .env.example .env   # bash: cp .env.example .env
   ```

   `.env`는 `.gitignore` 대상이라 저장소에 없습니다. 채우지 않으면 `application.yml`의
   `jwt.secret: ${JWT_SECRET_KEY}`가 해석되지 않아 **`Could not resolve placeholder 'JWT_SECRET_KEY'`** 오류로 기동이 실패합니다.
   (`.env` 파일 자체가 없어도 기동은 시도됩니다 — `Dotenv.configure().ignoreIfMissing()`)

2. **DB** — H2 인메모리(`jdbc:h2:mem:security`)라 따로 설치할 DB가 없습니다. `ddl-auto: create`이므로 재기동하면 데이터는 초기화되고, 초기 사용자·채팅방은 `DataInitializer`/`RoomDataInitializer`가 다시 만듭니다.

3. **포트** — 8080으로 뜹니다. 이미 쓰는 중이면 `application.yml`에 `server.port`를 추가해 바꿉니다.

4. **실행** — `./gradlew bootRun` (Windows: `.\gradlew.bat bootRun`) 후 `http://localhost:8080/loginPage`

5. **테스트 계정** — 회원가입 화면·API가 없습니다. `DataInitializer`가 만드는 아래 세 계정으로만 로그인합니다.

   | username | password |
   |---|---|
   | `user1` | `pass1` |
   | `user2` | `pass2` |
   | `user3` | `pass3` |

   채팅은 브라우저 두 개(일반 창 + 시크릿 창)를 띄워 각각 `user1`, `user2`로 로그인하면 주고받는 걸 볼 수 있습니다.

> 같은 내용이 프로젝트 루트의 `설정.txt`에도 있습니다.

## 문서 목록

- [`stomp설명.md`](stomp설명.md) — 이 프로젝트(WebSocket + STOMP + JWT 채팅)의 실제 구조·동작 설명
- [`나만의참고.md`](나만의참고.md) — ⚠️ 이 프로젝트 설명이 아니라 저자의 **범용 Spring Boot 보일러플레이트 설계 메모**
