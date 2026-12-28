---
layout: default
title: spring_csr_final
---

# spring_csr_final

원본 프로젝트 폴더 구조를 반영한 설명 문서 목록입니다.

## 완성 화면 미리보기

수업을 끝까지 따라오면 만들어지는 화면입니다.

**메인 — 주요 기능 소개**

![메인 화면](images/수업완료화면1.png)

**로그인 — 일반 로그인 + 카카오/구글 OAuth2**

![로그인 화면](images/수업완료화면2.png)

**마이페이지 — 로그인 제공자별 사용자 정보** *(이메일은 예시 값으로 가렸습니다)*

![마이페이지 화면](images/수업완료화면3.png)

**실시간 채팅 — 두 계정이 같은 방에서 대화 (왼쪽: 일반 로그인, 오른쪽: 카카오 로그인)**

![채팅 화면](images/수업완료화면4.png)

---

## 실행 전제 (클론 직후 처음 돌릴 때)

1. **환경변수** — `spring_csr_final/`의 `.env.example`을 `.env`로 복사하고 값을 채웁니다.

   ```powershell
   Copy-Item .env.example .env
   ```

   `.env`는 `.gitignore` 대상이라 저장소에 없습니다. `JWT_SECRET_KEY`, 카카오·구글 OAuth2 키가 필요하며,
   비어 있으면 `Could not resolve placeholder '...'` 오류로 기동이 실패합니다.
   (`.env` 파일 자체가 없어도 기동 시도는 됩니다 — spring-dotenv의 `ignoreIfMissing` 기본값이 true)

2. **DB** — MariaDB가 **`localhost:3406`** 에 떠 있어야 합니다(로컬 설정 `jdbc:mariadb://localhost:3406/test`, 계정 `test/test`).

   ```powershell
   docker run -d --name mariadb-test -p 3406:3306 `
     -e MARIADB_ROOT_PASSWORD=your_root_password `
     -e MARIADB_DATABASE=test -e MARIADB_USER=test -e MARIADB_PASSWORD=test `
     mariadb:10.11
   ```

   **통합테스트(`./gradlew test`)도 같은 DB를 씁니다.** 자세한 내용은 [`테스트코드_정리.md`](테스트코드_정리.md) 9절 참고.

3. **포트** — 앱은 8080으로 뜹니다.

4. **실행** — `./gradlew bootRun` (Windows: `.\gradlew.bat bootRun`) 후 `http://localhost:8080`

5. **테스트 계정** — `data-users.sql` 시드가 자동으로 들어갑니다(로컬 프로파일 `spring.sql.init.mode: always`).

   | username | password | 비고 |
   |---|---|---|
   | `gks930620` | `1234` | 통합테스트도 이 계정을 씁니다 |
   | `user4` ~ `user12` | `1234` | 채팅 상대역 등 두 계정으로 실습할 때 사용 |

   > `user13` 이후 계정은 비밀번호 해시가 달라 평문을 알 수 없습니다. 위 계정만 로그인됩니다.
   > 소셜 계정(`kakao...`, `google...`)은 비밀번호 로그인이 되지 않습니다(OAuth2 전용).
   > 직접 만들고 싶으면 회원가입(`/signup`)이나 `POST /api/users`를 쓰면 됩니다.

---

## 문서 목록

- [`csr_프로젝트_구조_정리.md`](csr_프로젝트_구조_정리.md)
- [`REST_API_REFACTOR.md`](REST_API_REFACTOR.md)
- [`개념/CORS_CSRF_개념정리.md`](개념/CORS_CSRF_개념정리.md)
- [`개념/Swagger_Actuator_사용법.md`](개념/Swagger_Actuator_사용법.md)
- [`나만의참고.md`](나만의참고.md)
- [`동작설명용/API요청흐름및에러처리가이드.md`](동작설명용/API요청흐름및에러처리가이드.md)
- [`동작설명용/security oauth2 및 일반로그인 방법.md`](동작설명용/security%20oauth2%20및%20일반로그인%20방법.md)
- [`동작설명용/STOMP_채팅방_구조와_생성기능_가이드.md`](동작설명용/STOMP_채팅방_구조와_생성기능_가이드.md)
- [`동작설명용/토큰재발급_테스트_가이드.md`](동작설명용/토큰재발급_테스트_가이드.md)
- [**배포 강의 (처음이라면 여기부터)**](../배포/) — 배포가 무엇인지, 가장 간단한 구성은 무엇인지
- [`배포/0.도커와 배포 요약.md`](배포/0.도커와%20배포%20요약.md)
- [`배포/1.DOCKER_GUIDE.md`](배포/1.DOCKER_GUIDE.md)
- [`배포/1-1.Docker_로컬_문제_해결_가이드.md`](배포/1-1.Docker_로컬_문제_해결_가이드.md)
- [`배포/2.RAILWAY_배포_가이드.md`](배포/2.RAILWAY_배포_가이드.md)
- [`배포/2-1. 실제 배포 시 고려해야 될 문제 가이드.md`](배포/2-1.%20실제%20배포%20시%20고려해야%20될%20문제%20가이드.md)
- [`서비스설계_정리.md`](서비스설계_정리.md)
- [`테스트코드_정리.md`](테스트코드_정리.md)
- [`파일테이블설계_정리.md`](파일테이블설계_정리.md)
