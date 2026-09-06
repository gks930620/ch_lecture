---
layout: default
title: SPRING_SSR_정리
---

# 📚 spring_ssr 프로젝트 전체 정리

> Spring Boot 3.3 + Thymeleaf SSR 방식의 커뮤니티 게시판 프로젝트  
> MVC 패턴 기본기 + IoC/DI, AOP 개념 학습 + 게시글·댓글·파일 기능 구현

---

## 📁 프로젝트 구조 개요

```
spring_ssr/
├── src/main/java/com/
│   ├── ch/basic/                 ← 실제 애플리케이션 (com.ch.basic)
│   │   ├── DemoApplication.java
│   │   ├── HomeController.java
│   │   ├── community/            ← 게시글 (SSR)
│   │   │   ├── comment/          ← 댓글 (REST API)
│   │   │   ├── dto/
│   │   │   └── repository/
│   │   ├── user/                 ← 회원 (세션 로그인)
│   │   ├── file/                 ← 파일 (첨부파일 + 에디터 이미지)
│   │   ├── api/                  ← 공공데이터 API 프록시
│   │   └── common/               ← 공통 (config, exception, scheduler, dto)
│   ├── ioc/step1~4/              ← IoC/DI 개념 학습용 코드
│   └── aop/step1~4/              ← AOP 개념 학습용 코드
├── src/main/resources/
│   ├── application.yml
│   ├── data-*.sql                ← 초기 데이터
│   └── templates/                ← Thymeleaf 템플릿
└── build.gradle
```

> ※ md 강의 문서는 `docs/spring_ssr/`에 있음 (프로젝트 내 `설계/` 폴더에서 이동됨)

### 기술 스택

| 항목 | 기술 |
|------|------|
| Framework | Spring Boot 3.3.4, Java 17 |
| View | Thymeleaf (SSR) |
| ORM | Spring Data JPA + QueryDSL 5.0 |
| DB | MariaDB |
| 빌드 | Gradle |
| 기타 | Lombok, spring-dotenv, Validation, AOP, DevTools |

---

## 🔧 실제 구현된 기능 정리

### 1. 게시글 (SSR — `@Controller`)

| 기능 | URL | HTTP | 처리 |
|------|-----|------|------|
| 목록 (검색+페이징) | `/community` | GET | QueryDSL 동적 쿼리, `PageResponse` |
| 작성 폼 | `/community/write` | GET | 로그인 필수 (Interceptor) |
| 작성 처리 | `/community/write` | POST | 글 등록 → 에디터이미지 연결 → 첨부파일 저장 → redirect |
| 상세 | `/community/{id}` | GET | 조회수 증가, 댓글·파일은 JS에서 API 호출 |
| 수정 폼 | `/community/{id}/edit` | GET | 로그인 필수 |
| 수정 처리 | `/community/{id}/edit` | POST | 글 수정 → 에디터이미지 동기화 → 파일삭제 → 새파일저장 |
| 삭제 | `/community/{id}/delete` | POST | 권한체크 → 파일고아처리 → 댓글삭제 → 게시글삭제 |

### 2. 댓글 (REST API — `@RestController`)

| 기능 | URL | HTTP | 응답 |
|------|-----|------|------|
| 목록 | `GET /api/communities/{id}/comments?page=0&size=10` | GET | JSON (PageResponse) |
| 작성 | `POST /api/communities/{id}/comments` | POST | JSON (201 Created) |
| 수정 | `PUT /api/communities/{id}/comments/{commentId}` | PUT | JSON |
| 삭제 | `DELETE /api/communities/{id}/comments/{commentId}` | DELETE | JSON |

### 3. 파일

| 기능 | Controller | URL | 용도 |
|------|-----------|-----|------|
| 다운로드 | `FileController` (@Controller) | `GET /files/download/{fileId}` | 첨부파일 다운로드 |
| 이미지 서빙 | `FileController` (@Controller) | `GET /uploads/{filename}` | 에디터 본문 이미지 |
| 목록 조회 | `FileApiController` (@RestController) | `GET /api/files?refId=&refType=&usage=` | JS fetch |
| 업로드 | `FileApiController` (@RestController) | `POST /api/files/upload` | 에디터 이미지 즉시 업로드 |

### 4. 회원

| 기능 | URL | HTTP |
|------|-----|------|
| 로그인 폼 | `/login` | GET |
| 로그인 처리 | `/login` | POST |
| 로그아웃 | `/logout` | POST |
| 회원가입 폼 | `/signup` | GET |
| 회원가입 처리 | `/signup` | POST |
| 마이페이지 | `/mypage` | GET |

### 5. 공공데이터 API 프록시

| 기능 | URL |
|------|-----|
| API 테스트 페이지 | `GET /api/test` → `templates/api.html` |
| 시군구별 관광기후지수 | `GET /api/proxy/city-climate` |
| 동네예보 | `GET /api/proxy/tour-forecast` |

### 6. 개념 학습용 코드 (standalone)

| 패키지 | 내용 |
|--------|------|
| `com.ioc.step1` | 직접 객체 생성 → 강한 결합 |
| `com.ioc.step2` | 인터페이스 + 생성자 주입 → IoC 시작 |
| `com.ioc.step3` | Assembler 도입 → IoC 컨테이너 원형 |
| `com.ioc.step4` | Spring 컨테이너 (@Configuration + @Bean) |
| `com.aop.step1` | AOP 없이 — 부가 로직 중복 |
| `com.aop.step2` | 프록시 패턴 — 수동 분리 |
| `com.aop.step3` | JDK Dynamic Proxy — 자동 프록시 |
| `com.aop.step4` | Spring AOP — @Aspect + Pointcut |

---

## 📊 아키텍처 요약

```
[브라우저]
   │
   ├─ SSR 요청 (GET/POST form) ──→ [LoginCheckInterceptor] ──→ [@Controller]
   │                                                              │
   │                                                    CommunityController
   │                                                    UserController
   │                                                    FileController
   │                                                              │
   │                                                      ┌──────┴──────┐
   │                                                  [Service]    [Service]
   │                                                      │            │
   │                                              [Repository]  [Repository]
   │                                              (JPA+QueryDSL)
   │
   ├─ REST API (JS fetch) ──→ [@RestController]
   │                           CommentApiController  (자체 세션 체크 → 401 JSON)
   │                           FileApiController
   │                           ApiProxyController    (공공API 프록시)
   │
   │  예외 발생 시:
   │   @Controller  → GlobalExceptionHandler  → error.html
   │   @RestController → ApiExceptionHandler  → JSON ErrorResponse
   │
   └─ 스케줄러
       FileCleanupScheduler (매일 04:00 — 고아 파일 물리삭제 + DB삭제)
```

