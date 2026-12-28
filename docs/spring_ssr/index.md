---
layout: default
title: spring_ssr
---

# spring_ssr

원본 프로젝트 폴더 구조를 반영한 설명 문서 목록입니다.

> **실행 전제** (직접 돌려보려면)
> - JDK 17 (Gradle이 자동으로 툴체인을 받아줌)
> - MariaDB가 `localhost:3406` 에 떠 있어야 함 (계정/비밀번호/DB명: `test`)
> - 프로젝트 루트의 `.env.example` 을 복사해 `.env` 작성 (공공데이터 API 키 — 비워 둬도 서버는 기동됨)
>
> - 실행: `./gradlew bootRun` (Windows: `.\gradlew.bat bootRun`) 후 `http://localhost:8080`
> - 테스트 계정: `user1` ~ `user20`, 비밀번호는 모두 `test1234`
>
> 자세한 방법은 [`공공데이터API_CORS_정리.md`](공공데이터API_CORS_정리.md)의 "실행 전제" 절 참고.

## 문서 목록

- [`SPRING_SSR_정리.md`](SPRING_SSR_정리.md)
- [`개념_00_목차.md`](개념_00_목차.md)
- [`개념_01_IoC_DI.md`](개념_01_IoC_DI.md)
- [`개념_02_MVC패턴.md`](개념_02_MVC패턴.md)
- [`개념_03_JPA_Entity.md`](개념_03_JPA_Entity.md)
- [`개념_06_Transaction.md`](개념_06_Transaction.md)
- [`개념_07_Session_Login.md`](개념_07_Session_Login.md)
- [`개념_08_Validation.md`](개념_08_Validation.md)
- [`개념_09_Exception.md`](개념_09_Exception.md)
- [`개념_10_AOP.md`](개념_10_AOP.md)
- [`개념_11_Filter_Interceptor.md`](개념_11_Filter_Interceptor.md)
- [`개념_12_스케줄러.md`](개념_12_스케줄러.md)
- [`서비스설계_정리.md`](서비스설계_정리.md)
- [`테스트코드_정리.md`](테스트코드_정리.md)
- [`파일테이블설계_정리.md`](파일테이블설계_정리.md)
- [`프로젝트_구조_정리.md`](프로젝트_구조_정리.md)
- [`협업.md`](협업.md)
- [`공공데이터API_CORS_정리.md`](공공데이터API_CORS_정리.md)
