---
layout: default
title: spring_ssr_security
---

# spring_ssr_security

원본 프로젝트 폴더 구조를 반영한 설명 문서 목록입니다.

## 실행 전제 (클론 직후 처음 돌릴 때)

1. **DB** — MariaDB가 **`localhost:3406`** 에 떠 있어야 합니다(`application.yml`의 `jdbc:mariadb://localhost:3406/test`, 계정 `test/test`).

   ```powershell
   docker run -d --name mariadb-test -p 3406:3306 `
     -e MARIADB_ROOT_PASSWORD=your_root_password `
     -e MARIADB_DATABASE=test -e MARIADB_USER=test -e MARIADB_PASSWORD=test `
     mariadb:10.11
   ```

   `ddl-auto: create`라 재기동할 때마다 테이블이 새로 만들어지고 `data-users.sql`이 다시 들어갑니다.

2. **환경변수** — 없습니다. `.env`도 쓰지 않습니다(DB 정보가 `application.yml`에 그대로 적혀 있습니다).

3. **포트** — 앱은 8080으로 뜹니다. 이미 쓰는 중이면 `application.yml`에 `server.port`를 추가해 바꿉니다.

4. **실행** — `./gradlew bootRun` (Windows: `.\gradlew.bat bootRun`) 후 `http://localhost:8080`

5. **테스트 계정** — 비밀번호는 모두 **`test1234`** 입니다(평문으로 시드된 뒤 `DataInitializer`가 BCrypt로 인코딩).

   | username | 권한 | 비고 |
   |---|---|---|
   | `admin` | `ADMIN,USER` | `/admin` 화면 확인용 |
   | `user1` ~ `user15` | `USER` | 일반 사용자 |

## 문서 목록

- [`security설명.md`](security설명.md)
- [`프로젝트_구조_정리.md`](프로젝트_구조_정리.md)
