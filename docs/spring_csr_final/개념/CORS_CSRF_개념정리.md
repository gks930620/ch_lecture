---
layout: default
title: CORS_CSRF_개념정리
---

# CORS & CSRF 개념 정리
## 🌐 CORS (Cross-Origin Resource Sharing)
### CORS란?
**다른 도메인에서 API를 호출할 수 있도록 허용하는 보안 정책**
브라우저는 기본적으로 **다른 도메인**의 API 호출을 차단합니다 (보안 목적).
---
## 현재 vs 미래 아키텍처
### 현재 (CORS 불필요)
```
[브라우저]
     ↓
[Spring Boot 서버] ─── HTML + API 모두 제공
localhost:8080
     │
     ├── /community (HTML 페이지)
     └── /api/communities (REST API)
→ 같은 도메인이라 CORS 불필요!
```
### 나중에 (CORS 필요!) ⭐
```
[브라우저]
     ↓
[웹 서버 (Nginx)]     [API 서버 (Spring Boot)]
https://my-app.com    https://api.my-app.com
     │                       │
     └── HTML/CSS/JS         └── @RestController만
         정적 파일                (ResponseBody)
→ 다른 도메인이라 CORS 필요!
```

### 왜 분리하나?
| 장점 | 설명 |
|------|------|
| **확장성** | API 서버만 스케일 아웃 가능 |
| **CDN** | 정적 파일을 CDN에서 제공 |
| **보안** | API 서버 숨기기 가능 |
| **유연성** | 프론트/백엔드 독립 배포 |

---

### 예시 상황
```
[프론트엔드]                    [백엔드 서버]
https://my-app.com     →→→     https://api.my-app.com
     ↑                              ↑
   도메인 A                       도메인 B
   ❌ 브라우저가 차단! (CORS 에러)
```
---
### 🔄 CORS 동작 흐름 (핵심!)
**브라우저가 먼저 백엔드에게 "허용해?"라고 물어본다!**
```
브라우저 (3000에서 받은 페이지)          백엔드 API (8080)
         │                                    │
         │  1️⃣ "야 8080, 3000에서 온         │
         │     요청 받아줄 수 있어?"          │
         │  ─────────────────────────────────→│
         │     (OPTIONS 요청 = Preflight)     │
         │                                    │
         │  2️⃣ 백엔드 응답:                  │
         │     "응, 3000은 허용해"            │
         │  ←─────────────────────────────────│
         │     (Access-Control-Allow-Origin)  │
         │                                    │
         │  3️⃣ 그제서야 진짜 요청 전송       │
         │  ─────────────────────────────────→│
         │     (GET /api/shops)               │
         │                                    │
         │  4️⃣ 데이터 응답                   │
         │  ←─────────────────────────────────│
         │     { shops: [...] }               │
```

### ❌ 백엔드가 허용 안 했으면?

```
브라우저 (3000)                          백엔드 API (8080)
         │                                    │
         │  1️⃣ "3000에서 온 요청 허용해?"    │
         │  ─────────────────────────────────→│
         │                                    │
         │  2️⃣ 백엔드: (CORS 설정 없음)      │
         │     "몰라, 안돼"                   │
         │  ←─────────────────────────────────│
         │                                    │
         │  ❌ 브라우저: "CORS 에러!"          │
         │     진짜 요청 안 보냄!              │
         │     (프론트 콘솔에 빨간 에러)       │
```

### ⚠️ "허용 안 하면 요청이 아예 안 간다"는 항상 맞는 말이 아니다 (Simple Request)

위 그림은 **preflight(OPTIONS)가 붙는 요청** 기준이다. 그런데 브라우저는 아래 조건을 **전부** 만족하는
요청에는 preflight를 보내지 않고 **본 요청을 바로 보낸다**. 이런 요청을 **Simple Request**라고 한다.

- 메서드가 `GET`, `POST`, `HEAD` 중 하나
- 브라우저가 기본으로 붙이는 헤더만 사용 (커스텀 헤더 없음 — `Authorization`도 커스텀에 해당)
- `Content-Type`이 `application/x-www-form-urlencoded`, `multipart/form-data`, `text/plain` 중 하나

이 경우 **서버 컨트롤러는 실제로 실행된다.** CORS 설정이 없어도 요청은 들어가서 DB가 바뀔 수 있고,
브라우저는 그 **응답만 JS에게 안 넘겨준다.** 프론트 화면에는 똑같이 "CORS 에러"로 보이지만,
서버 입장에서는 이미 처리가 끝난 뒤다.

> 그래서 **CORS는 서버를 지키는 보안장치가 아니다.** 서버를 지키는 건 인증(JWT/세션)과 CSRF 방어다.
> 자세한 비교표(설정별 · Simple/Preflight별 컨트롤러 실행 여부)는
> [⑤ Spring 기본 — `공공데이터API, CORS 정리.md`](../../spring_ssr/공공데이터API,%20CORS%20정리.md)의
> "Spring 설정별 CORS 동작 비교" 절에 있다.

### 🎯 누가 뭘 하나?

| 질문 | 답변 |
|------|------|
| 누가 물어봐? | **브라우저**가 자동으로 (프론트 코드와 무관) |
| 누가 대답해? | **백엔드 서버** (CORS 설정으로) |
| 누가 차단해? | **브라우저** (백엔드가 허용 안 하면) |
| 프론트는? | **아무것도 못 함** (브라우저가 막으니까) |

### 👨‍💻 프론트 vs 백엔드 역할

| 구분 | 프론트엔드 | 백엔드 |
|------|-----------|--------|
| **할 일** | 그냥 fetch/axios로 요청 | **CORS 허용 설정** |
| **코드** | `fetch('/api/...')` | `@CrossOrigin` 또는 CorsConfig |
| **권한** | 없음 (브라우저가 차단함) | **허용 여부 결정** |
> 💡 **결론: CORS 설정은 백엔드 개발자가 해야 한다!**
---
### 언제 CORS 에러가 발생하나?
| 상황 | CORS 필요 |
|------|----------|
| `localhost:3000` (React) → `localhost:8080` (Spring) | ✅ 필요 |
| `my-app.com` → `api.my-app.com` | ✅ 필요 |
| Flutter 앱 → `api.my-app.com` | ❌ 앱은 브라우저가 아니라 불필요 |
| 같은 도메인에서 호출 | ❌ 불필요 |

### 현재 프로젝트는?

```
[브라우저]
localhost:8080/community  →  localhost:8080/api/communities
       ↑                            ↑
    같은 도메인이라 CORS 불필요!
```
**하지만 프론트엔드를 다른 주소로 분리하면 CORS 설정이 필요하다.** (Flutter 앱은 브라우저가 아니라서 필요 없다)

### CORS 설정 방법

> ⚠️ **중요**: Spring Security를 쓰면 `SecurityConfig`에서 **`http.cors()`를 반드시 켜야** 한다.
> 설정 자체는 `CorsConfigurationSource` Bean으로 등록하는 방식을 쓴다. (이유는 아래 "CORS 설정은 어디에서 읽히나?")

```java
// △ WebMvcConfigurer 방식 — http.cors()를 켜지 않으면 Security 필터가 먼저 막아 적용되지 않는다
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) { ... }
}

// ✅ CorsConfigurationSource Bean 방식 — Security 필터에서 바로 사용됨
@Configuration
public class CorsConfig {
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:3000",     // React 개발 서버
            "http://localhost:8080",     // 로컬 개발
            "https://my-app.com"         // 운영 도메인
        ));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);  // 쿠키 허용 (JWT 쿠키용)

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
```
> 💡 위 코드는 개념 설명용 단순화 예시입니다. 실제 프로젝트의 `common/config/CorsConfig.java`는 허용 Origin이
> `localhost:3000/5173/8080`(운영 도메인은 주석 예시)이며 `setExposedHeaders(...)`, `setMaxAge(3600)`도 함께 설정되어 있습니다.

### SecurityConfig에서 CORS 활성화
```java
// CorsConfigurationSource Bean을 자동으로 찾아서 사용
http.cors(Customizer.withDefaults());
```

```



### CORS 설정은 어디에서 읽히나?

CORS 검사는 컨트롤러에 도착하기 **전에**, Security 필터 단계에서 끝나야 한다.

```
요청 → [Security 필터 체인 (CorsFilter)] → [DispatcherServlet] → Controller
```

`http.cors(Customizer.withDefaults())`는 이 자리에 CorsFilter를 넣고, 설정을 아래 순서로 찾는다.

1. `CorsConfigurationSource` Bean이 있으면 그것을 쓴다. ← 이 프로젝트
2. 없으면 Spring MVC의 CORS 설정(`addCorsMappings`, `@CrossOrigin`)을 가져다 쓴다.

| 상황 | 결과 |
|---|---|
| `http.cors()` + `CorsConfigurationSource` Bean | ✅ 동작 |
| `http.cors()` + `WebMvcConfigurer`의 `addCorsMappings` | ✅ 동작 |
| `http.cors()` **없이** `WebMvcConfigurer`만 | ❌ 인증이 필요한 API의 preflight(OPTIONS)를 Security가 먼저 막는다 |

즉 "`WebMvcConfigurer`라서 안 되는 것"이 아니라 "**`http.cors()`를 켜지 않아서** 안 되는 것"이다.
이 프로젝트는 Security가 쓰는 설정이라는 점이 분명하게 보이도록 Bean 방식을 쓴다.

### CORS 에러 메시지 예시

```
Access to XMLHttpRequest at 'http://localhost:8080/api/...' 
from origin 'http://localhost:3000' has been blocked by CORS policy
```
---







## 🛡️ CSRF (Cross-Site Request Forgery)

### CSRF란?
**사용자가 의도하지 않은 요청을 보내게 만드는 공격**

### 공격 시나리오

```
1. 사용자가 은행 사이트에 로그인 (세션 쿠키 저장됨)
2. 사용자가 악성 사이트 방문
3. 악성 사이트에서 숨겨진 폼이 자동 제출됨:
   <form action="https://bank.com/transfer" method="POST">
     <input name="to" value="해커계좌">
     <input name="amount" value="1000000">
   </form>
4. 브라우저가 쿠키를 자동으로 포함시켜 요청 전송!
5. 서버는 정상 요청으로 인식하고 송금 처리 😱
```

### CSRF 방어 방법

| 방법 | 설명 |
|------|------|
| **CSRF 토큰** | 폼에 랜덤 토큰 포함, 서버에서 검증 |
| **SameSite 쿠키** | 다른 사이트에서 쿠키 전송 차단 |
| **JWT 사용** | 쿠키 대신 헤더로 토큰 전송 |

### 현재 프로젝트에서 CSRF 설정

```java
// SecurityConfig.java
http.csrf(csrf -> csrf.disable());  // CSRF 비활성화
```

**왜 비활성화?**
- 일반적으로 JWT를 `Authorization` 헤더로 전송하면 CSRF 공격에 안전함
  (악성 사이트에서 헤더를 조작할 수 없으므로)
- **하지만 이 프로젝트는 HttpOnly 쿠키에 JWT를 저장**하므로, 쿠키는 자동 전송됨
- 따라서 **SameSite=Lax** 설정으로 방어 (현재 적용됨)
  - SameSite=Lax: 다른 사이트에서 **링크를 눌러 이동하는 최상위 내비게이션(top-level navigation) GET**일 때만 쿠키 전송
  - 즉 크로스사이트라도 `<img>`·`<iframe>`·fetch/XHR 같은 하위 리소스 요청은 GET이어도 쿠키가 안 붙고,
    POST/PUT/DELETE 같은 상태 변경 요청도 차단됨 (악성 폼 자동 제출 방어)
- 결론: CSRF 토큰 없이도 SameSite 쿠키로 충분히 안전

---
### CSRF 상태

| 항목 | 상태 |
|------|------|
| CSRF 토큰 | ❌ 비활성화 |
| JWT 저장 위치 | 🍪 HttpOnly 쿠키 (헤더 아님) |
| CSRF 방어 주체 | ✅ **SameSite=Lax** (쿠키 저장형이라 JWT만으로는 CSRF 방어 불가) |
| SameSite 쿠키 | ✅ Lax 설정 |
| **결론** | ✅ 안전함 |

---

