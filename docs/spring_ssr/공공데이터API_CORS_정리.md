---
layout: default
title: 공공데이터API, CORS 정리
---

# 실행 전제 (spring_ssr 프로젝트를 직접 돌려보려면)

1. **JDK 17** — Gradle 툴체인 설정이 있어 `gradlew` 실행 시 자동으로 맞춰집니다.
2. **MariaDB가 `localhost:3406`에 떠 있어야 합니다** (DB명/계정/비밀번호 모두 `test`). 도커가 있다면 한 줄로 준비할 수 있습니다.

   ```bash
   docker run -d --name mariadb-ssr -p 3406:3306 -e MARIADB_ROOT_PASSWORD=root -e MARIADB_DATABASE=test -e MARIADB_USER=test -e MARIADB_PASSWORD=test mariadb:11
   ```

3. **`.env` 작성** — 프로젝트 루트(`spring_ssr/`)의 `.env.example`을 복사해 `.env`를 만들고, 공공데이터포털에서 발급받은 인증키(URL 인코딩된 값)를 `API_SERVICE_KEY`에 넣습니다.

   ```bash
   cp .env.example .env     # Windows는 copy .env.example .env
   ```

   키를 비워 두어도 서버는 기동됩니다. 이 경우 공공데이터 API 조회 기능만 동작하지 않습니다.

---

# 공공 API 요청
-  공공데이터 API로 요청해야 하는 것은 실시간( 시간 단위를 떠나서... )으로 변하는 데이터입니다.   예를 들어  날씨, 미세먼지, 환율 등
- 1년에 한 번 정도만 바뀌는 데이터라면, 굳이 API 요청을 하기보다 파일을 내려받아 DB에 넣는 방식으로 충분합니다.


 # Spring API  여러방식 정리
| | RestTemplate | WebClient | RestClient | HttpInterface | Java HttpClient | OpenFeign |
|---|---|---|---|---|---|---|
| **Spring 버전** | 3.0+ | 5.0+ | 6.1+ | 6.0+ | Java 11+ | 외부 라이브러리 |
| **방식** | 동기 | 비동기/동기 | 동기 | 동기/비동기 | 동기/비동기 | 동기 |
| **선언형** | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| **상태** | ⚠️ 유지보수 모드 (신규 기능 없음) | 유지 | ⭐ 권장 | ⭐ 권장 | 표준 내장 | 유지 |
| **난이도** | 쉬움 | 복잡 | 쉬움 | 매우 쉬움 | 중간 | 매우 쉬움 |
| **Spring 의존성** | ✅ | ✅ | ✅ | ✅ | ❌ | ❌ |
| **추가 의존성** | 없음 | webflux 필요 | 없음 | 6.1+는 없음 ✅ | 없음 | spring-cloud 필요 |


참고  :  javascript가 비동기 요청을 하는 것은 위 표의 비동기/동기와 상관없습니다.
여기서 말하는 것은 서버의 컨트롤러 내에서의 비동기/동기 처리입니다.

```java
// 동기 - 순서대로 기다림 (총 300ms)
User user = restClient.get().uri("/users/1").retrieve().body(User.class);      // 100ms 대기
Order order = restClient.get().uri("/orders/1").retrieve().body(Order.class);  // 100ms 대기
Point point = restClient.get().uri("/points/1").retrieve().body(Point.class);  // 100ms 대기
// 3개를 순서대로 기다리니까 총 300ms

// 비동기 - 동시에 요청 (총 100ms)
Mono<User> user = webClient.get().uri("/users/1").retrieve().bodyToMono(User.class);
Mono<Order> order = webClient.get().uri("/orders/1").retrieve().bodyToMono(Order.class);
Mono<Point> point = webClient.get().uri("/points/1").retrieve().bodyToMono(Point.class);
// ⚠️ 여기까지는 "이렇게 요청하겠다"는 계획만 만든 것이다. Mono는 누군가 구독(subscribe/block)해야 실제로 요청이 나간다.

// 세 요청을 묶어 한 번에 보내고 모두 끝날 때까지 기다린다 → 가장 느린 것 기준 약 100ms
Tuple3<User, Order, Point> result = Mono.zip(user, order, point).block();
// user.block(); order.block(); point.block(); 처럼 하나씩 기다리면 다시 300ms가 된다
```

대부분은 동기 방식이면 충분하고,  비동기가 필요한 상황은 다음과 같습니다.
- 여러 외부 API를 동시에 호출해야 할 때
- 트래픽이 매우 많은 서비스 (스레드 효율 극대화)
- 대용량 데이터 스트리밍 처리

그래서 동기 방식으로 API 요청을 한다면 RestClient나 HttpInterface를 이용합니다.
처음에는 RestClient로 시작하고,  나중에 API 요청이 많아진다면 HttpInterface를 고려합니다.
비동기 요청이 필요할 때는 WebClient + HttpInterface 조합을 고려합니다.



# CORS : 내 브라우저에 열린 악성 사이트가, 내 로그인 상태로 다른 사이트의 데이터를 읽지 못하게 막는 장치

브라우저는 요청을 보낼 때 그 사이트의 쿠키를 자동으로 붙입니다. 내가 은행 사이트에 로그인해 둔 채 악성 사이트를 열었다고 해 봅시다.
악성 사이트의 자바스크립트가 은행 서버에 요청하면 **내 쿠키가 붙어서** 나가고, 응답을 읽을 수 있다면 내 계좌 정보가 그대로 넘어갑니다.
이것을 막으려고 브라우저는 다른 오리진의 응답을 자바스크립트가 읽지 못하게 합니다.

> 흔한 오해: "해커가 브라우저를 조작할 수 있어서 막는다" → 아닙니다. 해커는 브라우저를 쓸 필요 없이 직접 요청을 보내면 됩니다.
> SOP/CORS가 지키는 것은 서버가 아니라 **정상 사용자**입니다. 그래서 서버끼리의 요청에는 CORS가 없습니다.

그래서 기본적으로 브라우저는 다른 오리진으로의 요청을 막습니다.    (오리진 : protocol + host + port)
브라우저가  오리진이 다른 요청을 막는 대상은 javascript  ajax 등의 비동기 요청입니다.
`<img>`나 URL 직접 입력, a태그 등은 막지 않습니다.
공공API 서버가 다른 서버의 요청을 막는 것은 CORS가 아닙니다.  다른 서버의 요청을 막는 것은 인증키(그 외 IP 제한 등 여러 가지)입니다.

SOP (Same-Origin Policy) : 브라우저가 다른 오리진으로의 요청을 막는 보안 정책
CORS (Cross-Origin Resource Sharing) : 브라우저가 다른 오리진으로의 요청을 허용할지 말지 결정하는 메커니즘.
정리하면, CORS 막음 = CORS 허용 안 함 = 브라우저가 javascript  ajax  요청을 막음

참고 : ajax, fetch, xhr  등이 대상입니다.  xhr은 동기 요청도 가능하지만 이 역시 막습니다.  
         정확히는 비동기 요청을 막는다기보다는,  자바스크립트가 응답을 읽을 수 있는 모든 행위에 대해 CORS 검사를 한 뒤 브라우저가 막는 것입니다.

![CORS 차단 원리와 프록시 우회](spring_ssr_images/cors-preflight-proxy.svg)

## CORS 동작원리 =  브라우저가 javascript ajax 요청을 막는 과정
> ※ 아래 1~4단계는 **preflight(예비 요청)가 붙는 경우**의 흐름입니다.
> 모든 요청에 preflight가 붙는 건 아니고, 조건을 만족하면 예비 요청 없이 본 요청이 바로 갑니다(Simple Request).
> 그 경우의 흐름은 아래 "참고2"와 "Spring 설정별 CORS 동작 비교" 표를 보세요.

1. 브라우저의 javascript ajax가  공공API 서버로 요청을 시도합니다.
2.  브라우저는 먼저 공공API 서버에 물어봅니다(첫 번째 요청).
     "나는 a 오리진인데, 당신에게 요청해도 되나요?"  (preflight 요청)
3.  공공API 서버는  브라우저에게  "a 오리진은 CORS 허용 대상이 아니다"라고 응답합니다.   (정확히는 "a 오리진을 거부한다"가 아니라, 허용 목록에 a 오리진이 없다는 응답입니다)
4. 브라우저는  공공API 서버의 응답을 보고  a 오리진이 허용되지 않았다고 판단해  javascript ajax 요청을 막습니다.

 반대로
 3번에서 공공API 서버가  "a 오리진을 허용한다"고 응답하면 
 4번에서 브라우저는  a 오리진이 허용되었다고 판단해  javascript  ajax 요청을 진행합니다. (두 번째 요청)
참고 : 몇몇 공공API는 모든 오리진을 허용하기 때문에,  브라우저의 javascript ajax에서 직접 요청해도 CORS  문제가 발생하지 않을 수 있습니다.
참고2 : preflight 요청 없이 바로 요청하는 Simple Request도 있습니다.
 이 때는 2~3번(물어보고 답 받는 과정)이 없고, **본 요청이 서버로 그냥 갑니다. 즉 서버 컨트롤러가 실제로 실행됩니다.**
 브라우저는 그 응답에 허용 헤더가 없는 걸 보고 **응답만 javascript에게 안 넘겨줍니다.**
 화면에는 똑같이 CORS 에러로 보이지만 서버에서는 이미 처리가 끝난 뒤라는 점이 preflight와 결정적으로 다릅니다.
 (자세한 건 아래 "Spring 설정별 CORS 동작 비교" 표 참고)

##  공공API 요청 시 CORS 해결 방법
- 가장 정석적인 방법은 프록시 서버(내 스프링 서버)를 이용하는 것입니다.
- 아래는 공공API 서버가 CORS를 허용하지 않은 상태를 전제로 합니다.
1. 브라우저의 javascript => 공공API 서버.      브라우저가  기본적으로 막습니다.
2. 브라우저의 javascript => 내 spring 서버 => 공공API 서버
   내 spring 서버에서 공공API 서버로 요청을 보낼 때는 CORS 문제가 없습니다.
   (CORS는 브라우저가 자바스크립트를 막는 것이지, 서버에서 보내는 요청을 막는 것이 아닙니다)
   즉 내 spring 서버 => 공공API 서버 구간은 CORS와 전혀 상관이 없습니다.
   서버 간 요청을 막는 것은 CORS가 아니라 IP 제한이나 인증키 등입니다.

여기까지가 공공API에 요청할 때 문제가 되는 CORS에 관한 내용입니다.

-----------------------------------------------------------------


# 서버(Spring)개발자가 알아야 할 CORS와 CSRF
## 단순 공공API 호출이 아니라, 우리 회사의 여러 서버가 연동되는 상황에서의 CORS
1.  화면 HTML을 주는 서버(같은 회사의 8030) => 브라우저 javascript ajax => 내 spring 서버(같은 회사의 8080)              
2.  브라우저가 javascript ajax 요청을 하는 과정은 다음과 같습니다.
    브라우저의 javascript ajax가  내 spring 서버로 요청합니다. 브라우저는 먼저 내 spring 서버(8080)에 물어봅니다.
    "나는 8030 오리진인데,  spring 서버(8080)에 요청해도 되나요?"  (preflight 요청)

이때 내가 spring 서버(8080) 개발자이고  8030 오리진은 같은 회사의 요청이므로 허용해야 합니다.
그래서 allowedOrigins 설정에서 8030 오리진을 허용해 주면, 브라우저는 8030 오리진이 허용되었다고 판단해 
javascript  ajax 요청을 진행합니다. (두 번째 요청)

보통 8030 서버 개발자와 8080 서버 개발자가 다르면,  
화면 HTML을 주는 8030 서버 개발자가 8080 서버 개발자에게  "우리 화면에서 8080 서버로 ajax 요청을 할 예정이니 CORS를 허용해 달라" 
고 요청하고, 8080 서버 개발자가 allowedOrigins 설정에서 8030 오리진을 허용해 주는 식으로 협업이 이루어집니다.

    
# 주의사항 
A서버(API서버)에게 B서버가 데이터를 요청하는 것은 CORS와 상관없습니다.
서버끼리의 "데이터 주세요" 요청은 원래 다 됩니다. 
하지만 아무나 가져가면 안 되기 때문에 A서버(API서버)는 API key 같은 인증을 요구하는 것입니다.
이 인증만 통과하면 CORS 허용 여부와 상관없이 어떤 서버든 API서버에 요청할 수 있습니다.

CORS 허용은, A서버가 B오리진을 허용해 두었을 때 
B서버로부터 화면을 전달받은 브라우저에서 직접(ajax 등) 요청이 왔을 때 이를 허용하는 것입니다.








## Preflight가 발생하는 조건 (하나라도 해당되면 예비 요청을 먼저 보냄)
- 메서드: PUT, DELETE, PATCH 등 (GET/POST/HEAD가 아닌 것)
- 헤더: 내가 임의로 만든 헤더가 포함된 경우 (예: X-AUTH-TOKEN, Authorization)
- Content-Type: 다음 세 가지가 아닌 경우 → application/x-www-form-urlencoded, multipart/form-data, text/plain

## 반대로, preflight 없이 바로 보내는 Simple Request 조건 (전부 만족해야 함)
- 메서드: GET, POST, HEAD 중 하나
- 헤더: 브라우저가 기본으로 붙이는 헤더만 사용 (커스텀 헤더 없음)
- Content-Type: application/x-www-form-urlencoded, multipart/form-data, text/plain 중 하나

## Spring 설정별 CORS 동작 비교
> 전제: **B 오리진**에서 내 Spring 서버로 요청하는 상황

| 설정 | 구분 | Simple Request (B 오리진) | Preflight (B 오리진) |
|---|---|---|---|
| **1. 아무것도 설정 안 함** | 브라우저 동작 | 예비 요청 없이 본 요청을 바로 보냄 | `OPTIONS` 요청을 먼저 보냄 |
|  | 서버(Spring) 동작 | 검사 로직이 없으므로 그냥 통과 | `OPTIONS` 요청에 대해 정상적인 CORS 응답 헤더를 주지 않음 |
|  | 컨트롤러 실행 | **실행 됨** (DB 수정/삭제 발생 가능) | **실행 안 됨** (예비 요청 응답에 허용 헤더가 없어서 본 요청이 안 감) |
|  | JS 결과 | **에러** (서버는 실행했지만 브라우저가 응답을 JS에 안 넘김) | **에러** (예비 요청 단계에서 본 요청 차단) |
| **2. A 오리진만 허용** | 브라우저 동작 | 예비 요청 없이 본 요청을 바로 보냄 | `OPTIONS` 요청을 먼저 보냄 |
|  | 서버(Spring) 동작 | `CorsFilter`가 `Origin: B`를 확인하고 차단 | `CorsFilter`가 `OPTIONS` 요청을 받고 거부 |
|  | 컨트롤러 실행 | **실행 안 됨** (`403 Forbidden`) | **실행 안 됨** (본 요청 자체가 안 감) |
|  | JS 결과 | **에러** (서버가 거부함) | **에러** (예비 요청에서 탈락) |
| **3. Allow All (*)** | 브라우저 동작 | 예비 요청 없이 본 요청을 바로 보냄 | `OPTIONS` 요청을 먼저 보냄 |
|  | 서버(Spring) 동작 | 누구나 허용이므로 그냥 통과 | `OPTIONS` 응답에 `Access-Control-Allow-Origin: *` 등을 담아 응답 |
|  | 컨트롤러 실행 | **실행 됨** | **실행 됨** (예비 요청 통과 후 본 요청 실행) |
|  | JS 결과 | **성공** (`200 OK`) | **성공** (`200 OK`) |

> 핵심:
> - **CORS 미설정**이라고 해서 서버가 자동으로 막히는 것은 아니다.
> - **Simple Request**는 서버에서 실제 처리까지 될 수 있고, 그 뒤에 브라우저가 JS에게 응답을 차단할 수 있다.
> - **Preflight**는 본 요청 전에 브라우저가 먼저 확인하므로, 허용되지 않으면 본 요청 자체가 가지 않는다.

CORS가 허용되지 않는 데이터를 볼 수 없게 방어한다는 것은 브라우저가 js한테 응답을 안 보내는 것이고, 
서버개발자 입장에서는  1번 상황에서처럼  악의적인 사용자가 javascript ajax로   데이터 변경을 하면 안 되니까 
믿을 만한 오리진만 허용하도록 잘 설정해야 합니다.
그래서 서버개발자인 내가 믿을 만한 A 오리진만 허용하도록 CORS를 설정해서 
B 오리진에서 javascript ajax로 데이터 변경하는 걸 막았다면... 그럼 끝일까요?

그렇지 않습니다.  B오리진 사이트에서  내 서버의 데이터변경용 URL을  form 태그로 요청한다면?

## CSRF
그래서 나온게 CSRF 방어입니다.
**Spring Security의 CSRF 보호 기능**을 켜면 POST 요청이 왔을 때 CSRF 토큰이 없으면 403 Forbidden
(※ 이 프로젝트는 Spring Security를 사용하지 않으므로 CSRF 보호가 적용되어 있지 않음 — 개념 설명)

내 사이트의 화면에서는  서버에서 만든 CSRF 토큰이 함께 전달됩니다.

```html
<form action="https://bank.com/transfer" method="POST">
  <input name="_csrf" value="CSRF토큰값">
  <input name="amount" value="1000000">
  <input name="to" value="my">
  <button>송금</button>
</form>
```

해커의 사이트에서 이런 버튼을 만들고 사용자가 버튼을 누른다면  데이터가 변경될 수 있습니다.

```html
<form action="https://bank.com/transfer" method="POST">
  <input name="amount" value="1000000">
  <input name="to" value="hacker">
  <button>이벤트 당첨! 클릭하세요</button>
</form>
```

이런 form 태그로 POST 요청이 오면 CSRF 토큰이 없으니까 403 Forbidden이 발생하면서 데이터가 변경되지 않습니다.


참고 : CSRF는 GET 요청에는 적용되지 않습니다.   GET 요청은 애초에 상태 변경 없이 하는 것이 HTTP 설계 원칙이기 때문입니다.
참고 : CSRF는 자바스크립트 요청도 막습니다. 애초에 POST 요청에서 토큰이 있는지 없는지를 검사하는 것이기 때문입니다.
         A 오리진에서 자바스크립트 요청을 할 때  CSRF 토큰을 같이 보내면 됩니다.










