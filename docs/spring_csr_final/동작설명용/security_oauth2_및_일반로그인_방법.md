---
layout: default
title: security oauth2 및 일반로그인 방법
---

![웹과 앱의 OAuth2 로그인 흐름 비교](../images/web-vs-app-oauth2.svg)

웹/앱 OAuth2 + JWT 로그인 방식
- 웹 OAuth2 시작 URL은 `Oauth2LoginController`의 `/custom-oauth2/login/web/{provider}`를 사용한다.
  (`/oauth2/authorization/*` 기본 URL 대신 커스텀 URL을 사용해 흐름을 명확히 제어)
- 웹 OAuth2 성공 후 `OAuth2LoginSuccessHandler`에서 쿠키를 발급하고 `/`로 리다이렉트한다.
- 앱은 WebView OAuth2 시작 URL을 타지 않고, 네이티브 SDK 로그인 후 서버 API로 JWT를 발급받는다.
  (`/api/oauth2/providers/{provider}/tokens` — 앱이 보내는 건 **카카오/구글이 발급한 access token**이고,
   서버가 그 토큰으로 제공자에게 직접 신원을 확인한 뒤 우리 JWT를 발급한다)
- 이후 인증 방식은 OAuth2/일반 로그인 구분 없이 동일하다.
  (클라이언트가 보낸 **우리 서버의 JWT**를 매 요청마다 서버가 검증)

일반 JWT 로그인
-  일반 로그인 시도은 /api/login POST방식 으로 올 때 username,password가 body에 딸려서 오고
    이걸 자체로직으로  로그인여부 판단 (attemptAuthentication  :  웹 앱 가리지 않음)
-  로그인 성공 후 successfulAuthentication  :
    여기서는 웹 앱 구별  (oauth2의 successHandler랑 비슷.    웹은 쿠키,  앱은 json 형식으로 토큰 전달)

일반로그인 , oauth2로그인 이후  공통
-  로그인을 했다면 어떤 클라이언트든 토큰을 가지고 있고,  /api 로그인필요한 곳에 접근할 때
    JwtAccessTokenCheckAndSaveUserInfoFilter에서 매 요청마다 검증
    이 때 토큰 위치가 앱 웹 다르지만   양쪽에서 찾는 코드를 다 작성해서 찾기만 하면 됨
- 로그아웃은 기본적으로 logoutController보다는
  http.logout(logout -> logout  .logoutUrl("/api/logout").logoutSuccessHandler(customLogoutSuccessHandler));
  logoutSuccessHandler에서 jwt방식에 맞게 처리하면 됨.
   로그인 성공 처리(successfulAuthentication)와 달리 로그아웃은 웹/앱 분기가 없다.
   `CustomLogoutSuccessHandler`는 서버의 refresh 토큰을 삭제하고(브라우저는 쿠키, **앱은 `RefreshToken` 헤더**로 보낸 토큰) → 쿠키를 무조건 만료시키고(앱은 쿠키를 안 쓰므로 그냥 무시됨) → 웹/앱 공통으로 동일한 JSON 응답을 내려준다.
로그인 전 실패 처리 authenticationEntryPoint
-  앱 웹 구분 없이 그냥 메세지보내고 이 메세지에 따라 동작하는건 client측에 맡긴다.

가장 중요
-클라이언트 웹 앱을 구별하는 이유는 성공 시 토큰처리 때문임. 웹은 쿠키로.. 앱은 json으로
- 토큰은 -1로 설정해서 브라우저 꺼졌을 때 사라짐.
   토큰 유효값은 서버가 설정한 값 (expiration time)

OAuth2 Request Repository 주의사항 (State 유지)
- InMemoryAuthorizationRequestRepository에서 removeAuthorizationRequest를 구현할 때,
  Map에서 바로 remove를 해버리면 SuccessHandler에서 target(app/web) 정보를 확인할 수 없게 됨.
  (필터가 remove를 먼저 호출하고, 그 다음에 SuccessHandler가 실행되기 때문)
- 따라서 remove 대신 get을 사용하여 정보를 유지해야 함. (삭제는 SuccessHandler가 로그인 성공 후 하고, 실패한 요청은 5분 뒤 자동으로 지워진다)
- 웹은 정보가 없으면 기본값(web)으로 동작해서 우연히 되지만, 앱은 target=app 정보가 필수이므로 반드시 유지되어야 함.


state 확인 — "서버가 만든 값인가"와 "이 브라우저가 시작했는가"를 둘 다 본다
- 로그인을 시작할 때 state를 서버 Map과 브라우저 쿠키(`oauth2_state`, HttpOnly)에 함께 저장하고, 콜백에서 둘 다 맞아야 통과시킨다.
- Map만 확인하면, 공격자가 자기 로그인의 콜백 주소를 피해자에게 보내 **피해자를 공격자 계정으로 로그인**시킬 수 있다(로그인 CSRF).
- 쿠키는 로그인에 성공하면 지우고, 성공하지 못해도 5분 뒤 만료된다.
- 확인하는 테스트: `OAuth2StateIntegrationTest`


다중 서버 환경(Scale-out) 시 고려사항 (Redis 필요성)
- 현재 구현된 InMemoryAuthorizationRequestRepository는 서버 메모리(Map)에 데이터를 저장함.
- 단일 서버일 때는 문제없지만, 서버가 여러 대(L4/L7 로드밸런싱)일 경우 문제가 발생함.
  (예: 서버1에서 로그인 요청 -> 카카오 인증 -> 서버2로 리다이렉트 복귀 -> 서버2 메모리엔 정보가 없어서 실패)
- 이를 해결하기 위해 Redis와 같은 외부 공유 저장소를 사용해야 함.
  - 서버1이 Redis에 요청 정보 저장 (Key: state)
  - 서버2가 Redis에서 state로 조회 가능
- 따라서 실무/배포 환경에서 서버를 여러 대 띄운다면 Redis 기반의 Repository 구현이 필수적임.


> ⚠️ **과거 방식 참고** — 처음에는 앱도 서버의 OAuth2 시작 URL을 **WebView(앱 내 브라우저)로 열어** 로그인시켰다.
> `OAuth2LoginSuccessHandler`의 `target=app` 분기(리다이렉트로 토큰 전달)가 그때의 잔재다.
> **현재는 아래 결론대로 카카오·구글 모두 네이티브 SDK 방식으로 통일**되어 앱은 이 경로를 타지 않는다.

## 앱 OAuth2 로그인 URL 관련 정리

### 앱 OAuth2 (Native SDK 방식)
- 앱은 카카오/구글 모두 네이티브 SDK 방식으로 로그인한다.
- 네이티브 로그인으로 받은 **제공자 access token**을 서버
  `/api/oauth2/providers/{provider}/tokens`로 전송한다. (`{"accessToken": "..."}`)
- 서버의 `AppOAuth2Controller`가 그 access token 으로 제공자에게 사용자 정보를 조회하고
  (카카오 `https://kapi.kakao.com/v2/user/me`, 구글 `https://www.googleapis.com/oauth2/v3/userinfo`),
  **응답에 들어 있는 id 로만** 사용자 생성/조회 후 JWT 토큰을 발급한다.
- 조회하기 전에 그 토큰이 **우리 앱에 발급된 것인지** 먼저 확인한다(`AppTokenAudienceVerifier`).

> ⚠️ **id 를 body 로 받아서 그대로 믿으면 안 된다.**
> 이 URL은 로그인 전이라 `SecurityConfig`에서 `permitAll`이다. body 는 클라이언트가 아무 값이나 적어 보낼 수 있으므로
> `{"id": "남의 카카오 회원번호"}` 하나로 그 사람 계정의 JWT를 받아갈 수 있게 된다(인증 우회).
> 신원을 증명하는 건 제공자가 발급한 access token 뿐이고, **그 토큰으로 서버가 직접 조회한 결과만** 신뢰해야 한다.

> ⚠️ **진짜 토큰이라고 다 받아도 안 된다 — 토큰의 대상(audience) 확인**
> 사용자가 악의적인 다른 앱에 구글 로그인을 하면, 그 앱은 사용자의 **진짜** access token을 갖게 된다.
> 그 토큰을 우리 서버에 보내면 사용자 정보 조회까지 성공한다. 대상을 확인하지 않으면 다른 앱 운영자가 그 사용자로 로그인할 수 있다.
>
> | Provider | 확인 방법 | 비교 기준 (환경변수) |
> |---|---|---|
> | 구글 | `https://oauth2.googleapis.com/tokeninfo` 응답의 `aud` | `GOOGLE_APP_CLIENT_IDS` (비우면 `GOOGLE_CLIENT_ID`) |
> | 카카오 | `https://kapi.kakao.com/v1/user/access_token_info` 응답의 `app_id` | `KAKAO_APP_ID` (콘솔의 숫자로 된 앱 ID) |
>
> `KAKAO_APP_ID`가 비어 있으면 비교할 기준이 없으므로 앱 카카오 로그인은 **거부된다.**
> 웹 로그인은 Spring Security가 인가 코드를 우리 client-id로 직접 교환하므로 이 확인이 필요 없다.

### 정리
| Provider | 앱 로그인 방식 | 설명 |
|----------|--------------|------|
| 카카오 | Native SDK | `kakao_flutter_sdk` 패키지로 로그인 → 받은 access token 을 서버로 전송 |
| Google | Native SDK | WebView 금지, `google_sign_in` 패키지로 로그인 → 받은 access token 을 서버로 전송 |

### 결론
- **카카오, Google 모두 네이티브 SDK 방식으로 통일**
- 앱에서 네이티브 로그인 후 **제공자 access token**을 서버
  `/api/oauth2/providers/{provider}/tokens`로 전송
- 서버의 `AppOAuth2Controller`가 제공자에게 토큰을 검증한 뒤 JWT 발급
  (토큰이 가짜·만료이거나 우리 앱용이 아니면 401 `Invalid {provider} access token`)





