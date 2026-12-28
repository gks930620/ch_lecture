# ch_lecture

개발 입문자부터 1년차 개발자를 대상으로 하는 **웹개발 강의 자료 저장소**입니다.
Java 기초부터 Spring 백엔드, 인증(Security·OAuth2·JWT), 실시간 채팅, 배포까지 이어지는 강의 문서와 예제 프로젝트를 함께 담고 있습니다.

📖 **문서 사이트**: https://gks930620.github.io/ch_lecture/

## 커리큘럼 (⓪ 워밍업 + 12강)

| 순번 | 강의 | 폴더 |
|---|---|---|
| ⓪ | GitHub 정적사이트 만들기 | `github_pages` |
| ① | Java 기초 | `java_basic` |
| ② | DB 기초 (SQL) | `DB기초` (문서만) |
| ③ | 웹 기초 + JavaScript (HTML/CSS 포함) | `javascript_basic` |
| ④ | 동적 웹 (Servlet/JSP) | `web_basic` |
| ⑤ | Spring 기본 (DI·AOP·MVC·CRUD) | `spring_ssr` |
| ⑥ | Spring Security | `spring_ssr_security` |
| ⑦ | OAuth2 소셜로그인 | `spring_ssr_security_oauth2` |
| ⑧ | SSR 채팅 (WebSocket/STOMP) | `spring_ssr_security_oauth2_chat` |
| ⑨ | JWT Access/Refresh | `spring_csr_jwt_access_refresh` |
| ⑩ | JWT + OAuth2 | `spring_csr_jwt_oauth2` |
| ⑪ | CSR 채팅 | `spring_csr_chat` |
| ⑫ | CSR 최종 + 배포 (Docker/Railway) | `spring_csr_final` |
| 부록 | 배포 설명 (Railway 기준) | `배포` (문서만) |

## 저장소 구조

- **`docs/`** — 강의 설명 문서(md). GitHub Pages로 발행되며, 위 커리큘럼 폴더명과 1:1로 대응합니다.
- **루트의 프로젝트 폴더들** (`java_basic/`, `spring_ssr/`, `spring_csr_final/` 등) — 각 강의의 예제 코드 프로젝트입니다.
- **`강의목록.txt`** — 12강 커리큘럼 요약.

강의 문서는 [문서 사이트](https://gks930620.github.io/ch_lecture/)에서 학습 로드맵 순서대로 보는 것을 권장합니다.
