---
layout: default
title: jwt_oauth2설명
---

# CSR + JWT + OAuth2 (카카오/구글 로그인) 설명

> **프론트/백엔드 분리(CSR) 환경**에서 JWT(Access Token + Refresh Token) 인증 +  OAuth2(카카오/구글) 로그인  
> 전체코드 : [`spring_csr_jwt_oauth2/`](https://github.com/gks930620/ch_lecture/tree/master/spring_csr_jwt_oauth2) (이 저장소의 프로젝트 폴더)

---

## 1. 세션/JWT/OAuth2 개념 정리

| 개념 | 설명 |
|------|------|
| **세션 vs JWT** | 사용자 **인증 상태를 어디서 관리**하느냐의 차이 (서버 세션 vs 클라이언트가 보관하는 토큰) |
| **OAuth2** | 사용자 정보를 **어떻게 얻느냐**에 대한 것 (카카오 등 외부 제공자로부터) |

**전통적 SSR 방식**: OAuth2(인가코드) → 사용자정보 획득 → **세션에 저장**  
**프론트/백엔드 분리**: OAuth2(인가코드) → 사용자정보 획득 → **JWT로 인증 상태 관리**  

> ⚠️ "JWT로 관리"가 사용자정보를 토큰 안에 다 담는다는 뜻은 아니다.  
> 이 프로젝트에서 **사용자정보(email·nickname·roles 등)는 DB(UserEntity)** 에 저장되고,  
> **JWT에는 username(subject) + token_type 정도만** 담긴다. (세션 대신 토큰으로 "로그인 상태"를 유지하는 것)

이 프로젝트는 **프론트/백엔드 분리** 환경에서  
**백엔드가 OAuth2 인가코드 방식으로 사용자정보를 얻고, JWT(Access + Refresh Token)로 관리**하는 방식이다.

### 책임분배 (프론트 vs 백엔드)

**프론트는 인가코드만 백엔드로 전달**하고, 나머지는 전부 백엔드가 담당한다.

![웹 session방식](spring_csr_jwt_oauth2_images/jwt설명1/img.png)

- **보안성 증가**: Access Token(카카오)이 클라이언트에 노출되지 않음
- **클라이언트 부담 감소**: 인가코드만 받아서 서버로 넘기면 됨
- **토큰 관리가 서버에서 일관되게 이루어짐**

---

## 2. OAuth2 로그인 동작방식

### 2-1. 클라이언트가 로그인버튼 클릭 → 백엔드에 authorizationURL 요청

![클라이언트 로그인버튼 클릭](spring_csr_jwt_oauth2_images/jwt설명1/img_1.png)

클라이언트가 `localhost:8080/custom-oauth2/login/kakao`에 요청한다.

웹 세션방식에서는 `/oauth2/authorization/kakao`(Security 기본 URL)로 요청하면  
Security가 **302 redirect**로 브라우저를 카카오 로그인페이지로 보내주고,  
그 사이 필요한 정보(OAuth2AuthorizationRequest)는 **세션**에 담아둔다.

이 프로젝트는 세션을 쓰지 않으므로(`SessionCreationPolicy.STATELESS`) 이 정보를 담아둘 곳을 직접 만들어야 한다.

그리고 로그인 페이지로 보내는 방법이 두 가지 있다.

| 방법 | 어떻게 | 특징 |
|---|---|---|
| Spring 기본 URL로 이동 | `window.location.href = '/oauth2/authorization/kakao'` | 브라우저가 302를 따라가 카카오 화면이 열린다. CSR에서도 쓸 수 있다 |
| **URL을 JSON으로 받기** (이 프로젝트) | `fetch`로 URL을 받고 `window.location.href = authorizationUrl` | 앱 등 여러 클라이언트가 같은 API를 쓰기 좋다 |

> 주의: 기본 URL을 `fetch`로 호출하면 안 된다. fetch가 302를 받으면 **브라우저가 뒤에서 알아서 따라가 버려** 화면은 그대로이고,
> 카카오 페이지를 fetch로 읽으려다 CORS 오류가 난다. 화면을 옮기려면 `location.href`로 **이동**해야 한다.

이 프로젝트는 두 번째 방법을 골랐고, 그 일을 하는 게 Custom Controller다.

Controller에서 해야 할 일:
1. **OAuth2AuthorizationRequest 객체 저장** (세션 대신 직접 보관 — 로그인 요청 클라이언트 식별용)
2. **클라이언트에게 authorizationURL JSON으로 전달**

> **OAuth2AuthorizationRequest란?**  
> 로그인페이지를 요청한 클라이언트와 인가코드로 로그인 요청하는 클라이언트가 같은지 확인하는 객체.  
> `state` 파라미터의 핵심 목적은 **CSRF(Cross-Site Request Forgery) 방지**이다.  
> 공격자가 피해자의 브라우저를 통해 공격자의 인가코드로 redirect-uri를 요청하게 만드는 것을 방지하며,  
> "이 요청이 내가 시작한 OAuth2 로그인 흐름의 일부인지" 확인하여 **로그인 흐름의 무결성을 보장**한다.

> **세션이 없으면 "같은 브라우저인지"를 어떻게 확인할까?**
> 세션 방식은 `state`를 **그 브라우저의 세션 안에** 저장하므로 저절로 확인된다. 이 프로젝트는 세션이 없어 두 곳에 나눠 둔다.
>
> | 저장 위치 | 확인하는 것 |
> |---|---|
> | 서버의 Map | 우리 서버가 만든 state인가 (위조가 아닌가) |
> | 브라우저의 `oauth2_state` 쿠키 (HttpOnly) | **이 브라우저가** 시작한 로그인인가 |
>
> 콜백에서 주소의 `state`와 쿠키의 값이 같아야만 통과한다. **Map만 확인하면 부족하다.** 이런 공격이 가능하기 때문이다.
> 1. 공격자가 자기 카카오 계정으로 로그인하다가, 마지막 콜백 주소(`/login/oauth2/code/kakao?code=...&state=...`)를 열지 않고 복사한다.
> 2. 그 주소를 피해자에게 보낸다. state는 우리 서버가 만든 진짜 값이라 Map에 들어 있다.
> 3. 피해자가 열면 **공격자의 계정으로 로그인**된다. 모르고 입력한 개인정보나 결제 수단이 공격자 계정에 저장된다.
>
> 피해자의 브라우저에는 공격자의 쿠키가 없으므로 3번에서 401로 막힌다.
>
> ※ 쿠키를 받는 브라우저와 로그인하는 브라우저가 같아야 한다. 프론트엔드를 **다른 주소**에 따로 띄웠다면
> 이 URL을 `fetch(url, { credentials: 'include' })`로 호출해야 쿠키가 저장되고, 서버에도 그 주소를 허용하는 CORS 설정이 필요하다.

**Oauth2LoginController** — 이 URL은 SecurityConfig에서 **permitAll** 되어야 한다.

```java
@Controller
@RequestMapping("/custom-oauth2/login")
@RequiredArgsConstructor
public class Oauth2LoginController {

    private final InMemoryAuthorizationRequestRepository authorizationRequestRepository;

    @Value("${spring.security.oauth2.client.registration.kakao.client-id}")
    private String kakaoClientId;

    @Value("${spring.security.oauth2.client.registration.kakao.redirect-uri}")
    private String kakaoRedirectUri;

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String googleClientId;

    @Value("${spring.security.oauth2.client.registration.google.redirect-uri}")
    private String googleRedirectUri;

    @GetMapping("/kakao")
    public ResponseEntity<?> kakaoOauth2Login(HttpServletRequest request, HttpServletResponse response){
        String state = "" + UUID.randomUUID();

        // ✅ OAuth2AuthorizationRequest 직접 생성 (클라이언트 구별용)
        OAuth2AuthorizationRequest authorizationRequest = OAuth2AuthorizationRequest.authorizationCode()
            .authorizationUri("https://kauth.kakao.com/oauth/authorize")
            .clientId(kakaoClientId)
            .redirectUri(kakaoRedirectUri)
            .state(state)
            .attributes(attrs -> attrs.put("registration_id", "kakao"))
            .build();

        authorizationRequestRepository.saveAuthorizationRequest(authorizationRequest, request, response);
        // 기본은 session에 저장하는데, JWT방식에서는 session이 없으니까 서버 Map + 브라우저 쿠키에 저장. 서버 여러대면 Map 대신 DB 등.

        // ✅ Authorization URL 생성
        String authorizationUrl = "https://kauth.kakao.com/oauth/authorize"
            + "?client_id=" + kakaoClientId
            + "&redirect_uri=" + kakaoRedirectUri
            + "&response_type=code"
            + "&state=" + state;

        return ResponseEntity.ok(Map.of("authorizationUrl", authorizationUrl));
    }

    @GetMapping("/google")
    public ResponseEntity<?> googleOauth2Login(HttpServletRequest request, HttpServletResponse response){
        String state = "" + UUID.randomUUID();

        OAuth2AuthorizationRequest authorizationRequest = OAuth2AuthorizationRequest.authorizationCode()
            .authorizationUri("https://accounts.google.com/o/oauth2/auth")
            .clientId(googleClientId)
            .redirectUri(googleRedirectUri)
            .state(state)
            .attributes(attrs -> attrs.put("registration_id", "google"))
            .build();

        authorizationRequestRepository.saveAuthorizationRequest(authorizationRequest, request, response);

        String authorizationUrl = "https://accounts.google.com/o/oauth2/auth"
            + "?client_id=" + googleClientId
            + "&redirect_uri=" + googleRedirectUri
            + "&response_type=code"
            // scope가 2개면 공백으로 구분한다. URL에 공백을 그대로 두면 안 되므로 인코딩(profile%20email)
            + "&scope=" + URLEncoder.encode("profile email", StandardCharsets.UTF_8)
            + "&state=" + state;

        return ResponseEntity.ok(Map.of("authorizationUrl", authorizationUrl));
    }
}
```

> **URL에 공백을 그냥 두면 안 된다**  
> 구글은 scope를 여러 개 줄 때 `profile email`처럼 **공백**으로 구분한다.  
> 그런데 URL에는 공백을 그대로 넣을 수 없어서 `profile%20email`(또는 `+`)로 **인코딩**해야 한다.  
> 직접 문자열을 이어붙여 URL을 만들 때는 값에 공백·한글·`&` 같은 글자가 섞일 수 있으니  
> `URLEncoder.encode(값, StandardCharsets.UTF_8)`를 습관적으로 쓰자.

> **카카오 URL엔 왜 `scope`가 없을까?**  
> 구글 URL엔 scope가 붙지만 카카오 URL엔 scope가 없다.  
> 카카오는 개발자 콘솔의 **동의항목(기본 스코프)** 설정을 사용하기 때문에 URL에 scope를 명시하지 않아도 된다.  
> (필요하면 카카오도 `&scope=...`로 추가 지정할 수 있다.)

**InMemoryAuthorizationRequestRepository** — 세션 없이 OAuth2AuthorizationRequest를 관리하는 저장소.

```java
@Component
public class InMemoryAuthorizationRequestRepository implements
    AuthorizationRequestRepository<OAuth2AuthorizationRequest> {
    
    private static final String STATE_COOKIE = "oauth2_state";
    private static final Duration STATE_TTL = Duration.ofMinutes(5);

    @Value("${app.cookie.secure:false}")
    private boolean secureCookie;  // 로컬(HTTP): false, 운영(HTTPS): true

    private final Map<String, OAuth2AuthorizationRequest> authorizationRequests = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    @Override
    public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
        String state = verifiedState(request);
        if (state == null) {
            return null;
        }
        return authorizationRequests.get(state);
    }

    @Override
    public void saveAuthorizationRequest(OAuth2AuthorizationRequest authorizationRequest, HttpServletRequest request, HttpServletResponse response) {
        if (authorizationRequest == null) {
            return;
        }
        
        String state = authorizationRequest.getState();
        authorizationRequests.put(state, authorizationRequest);

        // 로그인을 시작한 브라우저에도 state를 심어 둔다 → 콜백에서 대조 (verifiedState 참고)
        addStateCookie(response, state, STATE_TTL);

        // 5분 후 자동 삭제 (보안 상 Authorization Request를 계속 들고 있을 필요 없음)
        scheduler.schedule(() -> authorizationRequests.remove(state), STATE_TTL.toMinutes(), TimeUnit.MINUTES);
    }

    @Override
    public OAuth2AuthorizationRequest removeAuthorizationRequest(HttpServletRequest request,HttpServletResponse response) {
        String state = verifiedState(request);
        if (state == null) {
            return null;
        }
        addStateCookie(response, "", Duration.ZERO);  // 다 쓴 쿠키는 지운다
        return authorizationRequests.remove(state);
    }

    /**
     * 콜백으로 돌아온 state가 "이 브라우저에서 시작한 로그인"의 것인지 확인하고, 맞으면 state를 돌려준다.
     *
     * 서버 Map에 state가 있는지만 보면 "누군가 시작한 로그인"인 것만 알 수 있다.
     * 공격자가 자기 로그인의 콜백 주소를 피해자에게 보내면, 피해자가 공격자 계정으로 로그인되는 것을 막지 못한다(로그인 CSRF).
     * 로그인을 시작할 때 심어 둔 쿠키는 그 브라우저에만 있으므로, 둘이 같아야만 통과시킨다.
     */
    private String verifiedState(HttpServletRequest request) {
        String state = request.getParameter("state");
        if (state == null || request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (STATE_COOKIE.equals(cookie.getName()) && state.equals(cookie.getValue())) {
                return state;
            }
        }
        return null;
    }

    private void addStateCookie(HttpServletResponse response, String value, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(STATE_COOKIE, value)
            .httpOnly(true)        // 자바스크립트로 읽을 수 없게
            .secure(secureCookie)  // 운영(HTTPS)에서는 true
            .sameSite("Lax")       // 카카오/구글에서 돌아오는 화면 이동(GET)에는 붙고, 다른 사이트의 POST에는 붙지 않는다
            .path("/")
            .maxAge(maxAge)        // 0이면 삭제
            .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }
}
```

### 2-2. 클라이언트가 카카오 로그인페이지 요청 → ID/PW 입력 → 인가코드 받기

![카카오 로그인페이지 요청](spring_csr_jwt_oauth2_images/jwt설명1/img_2.png)
![인가코드 받기](spring_csr_jwt_oauth2_images/jwt설명1/img_3.png)

서버로부터 받은 authorizationURL로 카카오서버에 로그인페이지를 요청하고,  
ID/PW를 입력하면 카카오서버가 인가코드를 발급한다.  
이 부분은 클라이언트가 알아서 처리한다.

### 2-3. 클라이언트가 redirect-uri로 백엔드서버에 요청

![redirect-uri 요청](spring_csr_jwt_oauth2_images/jwt설명1/img_4.png)

클라이언트는 **인가코드 + state**를 포함해서 백엔드 서버의 redirect-uri로 요청한다.  
이 **state 값**이 처음에 저장한 OAuth2AuthorizationRequest를 식별하는 데 쓰인다. 브라우저에 심어 둔 `oauth2_state` 쿠키와 값이 같은지도 함께 확인한다.

> **브라우저**: 카카오 서버가 HTTP 302 응답으로 브라우저를 **자동 redirect** 시킨다.  
> **앱(CSR)**: redirect를 가로채서 클라이언트가 **직접** 백엔드에 인가코드+state를 요청해야 한다. (이때 처음 URL을 받을 때 저장된 `oauth2_state` 쿠키도 함께 보내야 한다. 앱에서는 네이티브 SDK로 로그인한 뒤 토큰만 서버에 보내는 `spring_csr_final` 방식이 더 간단하다)

> **이 프로젝트의 redirect-uri는 "백엔드" 주소다** (`application.yml`: `http://localhost:8080/login/oauth2/code/kakao`).  
> 그래서 카카오가 이 백엔드 URL로 redirect하면 Spring의 `OAuth2LoginAuthenticationFilter`가 **코드→토큰→유저정보→JWT까지 자동으로** 처리한다. (학습 편의상 이렇게 구성)  
> 진짜 프론트/백 분리(프론트가 다른 오리진)라면, redirect-uri를 **프론트 주소**로 두고 프론트가 받은 `code`를 백엔드 **커스텀 API**로 다시 보내며, 이때는 Spring 자동처리(`/login/oauth2/code/*`)가 아니라 별도의 코드 교환 로직이 필요하다.

### 2-4. 백엔드서버에서 카카오 OAuth2 로그인과정 → JWT 발급

![백엔드 로그인과정](spring_csr_jwt_oauth2_images/jwt설명1/img_5.png)

OAuth2AuthorizationRequest 검사(같은 클라이언트인지 확인) 후:  
**인가코드로 토큰요청 → 카카오 access token 획득 → UserRequest → 유저정보 획득 → CustomOAuth2UserService → DB저장**

> ※ **Client Secret을 넣는 이유** — 카카오 개발자 콘솔에서 새로 만든 앱은 **클라이언트 시크릿이 활성화된 상태**로 생성된다
> ([카카오 공식 문서](https://developers.kakao.com/docs/ko/kakaologin/prerequisite)). 이때 secret을 보내지 않으면 토큰 발급이 실패한다.
> - 값 확인: 콘솔의 **앱 > 플랫폼 키 > REST API 키 > 클라이언트 시크릿**
> - 카카오는 Basic 헤더 인증을 지원하지 않으므로 **`client_secret_post`를 반드시 적는다.** 안 적으면 기본값 `client_secret_basic`이 적용돼 401이 난다.
> - 예전에 만들어 시크릿이 **비활성화**된 앱이라면 `client-secret` 줄을 지우고 `client-authentication-method: none`으로 바꾼다.

> 여기서 "access token"은 **카카오 인증서버가 발급한 카카오 access token**이다.  
> 이후 섹션 3에서 설명하는 "Access Token"은 **우리 서버가 JWT로 발급한 access token**으로 다른 것이다.

이름이 같아서 가장 헷갈리는 지점이라, 두 토큰이 **각각 어느 구간에서만 오가는지** 그림으로 정리하면 이렇다.

![카카오 토큰과 우리 JWT의 구간 차이](spring_csr_jwt_oauth2_images/kakao-vs-our-token.svg)

이 과정은 Security의 `OAuth2LoginAuthenticationFilter`가 자동으로 처리해주며,  
우리가 설정할 건 SecurityConfig에서  
`authorizationRequestRepository`를 위에서 만든 `InMemoryAuthorizationRequestRepository`로 지정해주는 것이다.

```java
http.oauth2Login(oauth2 -> oauth2
    .authorizationEndpoint(authEndpoint -> authEndpoint
        .authorizationRequestRepository(authorizationRequestRepository)) // ✅ 직접 구현한 저장소
    .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
    .successHandler(oAuth2LoginSuccessHandler) // ✅ 로그인 성공 시 JWT 발급
    .failureHandler((request, response, exception) -> {
        exception.printStackTrace();
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
    })
);
```

![로그인과정 상세](spring_csr_jwt_oauth2_images/jwt설명2/img_2.png)

![successHandler JWT 발급](spring_csr_jwt_oauth2_images/jwt설명1/img_6.png)

이후 **OAuth2LoginSuccessHandler**에 의해 **Access Token + Refresh Token 발급**.

**CustomOAuth2UserService** — OAuth2 유저정보를 우리 DB에 저장 (OAuthProvider enum으로 provider별 분기)

```java
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = false)
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // 카카오로그인이든 구글로그인이든 폼로그인이든 똑같은 서비스를 제공하기 위해 DB 저장

        OAuth2User oAuth2User = super.loadUser(userRequest); // user-info-uri에서 유저정보를 가져옴

        String registrationId = userRequest.getClientRegistration().getRegistrationId(); // "kakao" or "google"
        Map<String, Object> attributes = oAuth2User.getAttributes();

        // ✅ OAuthProvider enum으로 provider별 분기 처리 (카카오/구글 등 각 provider마다 응답 구조가 다름)
        OAuthProvider provider = OAuthProvider.from(registrationId);

        // DB에서 사용자 조회 (없으면 생성)
        String providerUsername = provider.extractUsername(attributes); // "kakao123456" or "google123456"
        UserEntity user = userRepository.findByUsername(providerUsername);
        if (user == null) {  // 해당 provider로 처음 로그인
            user = provider.toUserEntity(attributes, passwordEncoder);
            userRepository.save(user);
        } else if (!registrationId.equals(user.getProvider())) {
            // 아이디는 같은데 이 제공자로 가입한 계정이 아니다 → 연결하지 않는다 (아래 "소셜 계정 선점" 참고)
            throw new OAuth2AuthenticationException(new OAuth2Error("account_conflict"),
                    "같은 아이디의 일반 계정이 이미 있습니다.");
        } else {  // 재로그인 → provider에서 변경된 정보 반영
            user.setEmail(provider.extractEmail(attributes));
            user.setNickname(provider.extractNickname(attributes));
            // save() 호출이 없지만 @Transactional + JPA 변경감지(dirty checking)로 커밋 시 자동 반영된다
        }

        // Entity → DTO 변환 후 전달 (Entity는 Service 계층까지만)
        return new CustomUserAccount(UserDTO.from(user), attributes);
    }
}
```

> **OAuthProvider enum** — 카카오/구글 등 provider마다 다른 응답 구조를 각 enum 상수가 처리한다.  
> `toUserEntity()`, `extractUsername()`, `extractEmail()`, `extractNickname()` 등을 provider별로 구현.  
> 새로운 OAuth2 provider 추가 시 enum 상수를 추가하고, `isReservedUsername()`의 형식에도 넣는다.

> ⚠️ **소셜 계정 선점(pre-hijacking) 막기**
>
> 소셜 회원의 아이디는 `kakao` + 회원번호처럼 규칙이 정해져 있다. 공격자가 피해자의 회원번호를 알아내 `kakao1234567890`으로
> **먼저 일반 가입**해 두면 어떻게 될까? 나중에 피해자가 카카오 로그인을 할 때 아이디가 같다는 이유로 그 계정에 연결되고,
> 비밀번호를 아는 공격자도 같은 계정에 들어올 수 있다.
>
> 그래서 두 곳에서 막는다.
> 1. **가입할 때**(`JoinService`): `kakao`·`google` 뒤에 숫자가 오는 아이디는 일반 가입을 거부한다.
> 2. **소셜 로그인할 때**(`CustomOAuth2UserService`): 아이디가 같아도 `provider`가 다르면 연결하지 않고 로그인을 실패시킨다.
>
> 핵심은 2번이다. "아이디가 같다"는 "같은 사람이다"를 뜻하지 않으므로 **어떻게 가입한 계정인지까지** 확인해야 한다.

**OAuth2LoginSuccessHandler** — 로그인 성공 시 JWT 발급

```java
@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtUtil jwtUtil;
    private final RefreshService refreshService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        CustomUserAccount customUserAccount = (CustomUserAccount) authentication.getPrincipal();

        String accessToken = jwtUtil.createAccessToken(customUserAccount.getUsername());
        String refreshToken = jwtUtil.createRefreshToken(customUserAccount.getUsername());

        // ✅ Refresh Token 저장 (Service를 통해)
        refreshService.saveRefresh(refreshToken);

        response.setContentType("application/json");
        response.getWriter().write(new ObjectMapper().writeValueAsString(
            Map.of("access_token", accessToken, "refresh_token", refreshToken)
        ));
    }
}
```

### 2-5. 로그인 성공 이후

![로그인 이후 access token 사용](spring_csr_jwt_oauth2_images/jwt설명1/img_7.png)

로그인 성공 후에는 카카오 유저정보가 우리 DB에 저장되어 있으므로  
**일반 JWT 로그인과 완전히 동일하게** Access Token, Refresh Token을 사용하면 된다.

---

## 3. JWT 토큰 구조

| 토큰 | 용도 | 만료시간 | 저장 |
|------|------|----------|------|
| **Access Token** | API 요청 시 인증용 | 짧게 (테스트: 1분) | 클라이언트 |
| **Refresh Token** | Access Token 재발급용 | 길게 (테스트: 5분) | 클라이언트 + **서버 DB** |

- Access Token 만료 시 → Refresh Token으로 재발급 요청
- Refresh Token은 **서버 DB(RefreshEntity)에도 저장**하여 폐기(로그아웃) 관리
- 재발급 시 기존 Refresh Token 삭제 후 새 토큰 발급 (**Refresh Token Rotation**)

> **JWT secret 키 길이 주의** — 이 프로젝트는 HMAC 서명(`Keys.hmacShaKeyFor`)을 쓴다. 키 길이에 따라 HS256/384/512가 자동으로 선택된다.  
> HS256은 **최소 256bit(=영문/숫자 32자 이상)** 키가 필요하며, 너무 짧으면 기동 시 `WeakKeyException`이 발생한다.  
> `JWT_SECRET_KEY` 환경변수(`.env`)에 32자 이상의 문자열을 넣자.

### token_type claim

JWT 토큰 내부에 `token_type` claim(`"access"` 또는 `"refresh"`)을 넣어 토큰 종류를 구분한다.  
클라이언트가 refresh token을 Authorization 헤더에 넣어 `/api/refresh/reissue`를 요청할 때,  
`JwtAccessTokenCheckAndSaveUserInfoFilter`가 refresh token을 access token처럼 처리하지 않도록 하기 위함.

### Refresh Token Rotation을 하는 이유

- 재발급 시 기존 refresh token을 **삭제**하고 새 refresh token을 발급
- **탈취된 refresh token**으로 재발급을 시도하면, 이미 삭제(rotation)되었으므로 실패
- 정상 사용자가 먼저 재발급을 받으면 공격자의 토큰은 자동으로 무효화됨
- 즉, **refresh token 탈취 시 피해를 최소화**하는 보안 전략

![Refresh Token Rotation 탈취 시나리오 타임라인](spring_csr_jwt_oauth2_images/refresh-rotation-timeline.svg)

---

## 4. 일반 JWT 로그인 (ID/PW)

OAuth2가 아닌 일반 ID/PW 로그인도 동일한 JWT 방식으로 처리된다.

### 로그인 검증 흐름

```
JwtLoginFilter.attemptAuthentication()
  → AuthenticationManager.authenticate()
    → CustomUserDetailsService.loadUserByUsername()  ← DB에서 사용자 조회
      → CustomUserAccount 반환
    → 비밀번호 비교
  → 성공: successfulAuthentication() → JWT 발급
  → 실패: unsuccessfulAuthentication() → 필터가 직접 401 + {"error": "아이디 비번 틀림."} 응답
```

> 실패 응답을 `SecurityConfig`의 `authenticationEntryPoint`까지 넘기지 않고 **필터가 그 자리에서 끝낸다**.  
> 부모 클래스의 기본 실패 처리(`super.unsuccessfulAuthentication`)는 `sendError(401)`을 호출하는데,  
> 이건 응답을 끝내는 게 아니라 `/error`로 **ERROR 디스패치를 한 번 더** 돌리는 우회 경로라  
> 최종 응답이 `/error` 처리와 인가 설정에 따라 달라진다. 메시지가 이미 정해져 있으면 직접 응답하는 편이 예측 가능하다.

### JwtLoginFilter (/login 처리)

```java
// /login URL일 때 동작. OAuth2 로그인과는 상관없음!
@RequiredArgsConstructor
public class JwtLoginFilter extends UsernamePasswordAuthenticationFilter {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final RefreshService refreshService;

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) {
        try {
            // API서버 분리 방식이므로 username, password는 body에 포함되어 옴
            // UsernamePasswordAuthenticationFilter는 parameter를 처리하므로 body 처리를 위해 재정의
            Map<String, String> credentials = new ObjectMapper().readValue(request.getInputStream(), HashMap.class);
            String username = credentials.get("username");
            String password = credentials.get("password");

            UsernamePasswordAuthenticationToken authRequest =
                UsernamePasswordAuthenticationToken.unauthenticated(username, password);
            this.setDetails(request, authRequest);
            return authenticationManager.authenticate(authRequest);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse authentication request", e);
        }
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response,
                                             FilterChain chain, Authentication authResult) throws IOException, ServletException {
        CustomUserAccount customUserAccount = (CustomUserAccount) authResult.getPrincipal();

        String accessToken = jwtUtil.createAccessToken(customUserAccount.getUsername());
        String refreshToken = jwtUtil.createRefreshToken(customUserAccount.getUsername());

        // ✅ Refresh Token 저장 (Service를 통해)
        refreshService.saveRefresh(refreshToken);

        response.setContentType("application/json");
        response.getWriter().write(new ObjectMapper().writeValueAsString(
            Map.of("access_token", accessToken, "refresh_token", refreshToken)
        ));
    }

    // 로그인 실패 → 필터가 직접 401 + JSON 응답 (entryPoint를 거치지 않는다)
    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request,
        HttpServletResponse response, AuthenticationException failed) throws IOException, ServletException {
        SecurityContextHolder.clearContext();
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);   // 로그인 실패도 401로 하는게 보통
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\": \"아이디 비번 틀림.\"}");
    }
}
```

### JwtAccessTokenCheckAndSaveUserInfoFilter (매 요청마다 토큰 검증)

```java
@RequiredArgsConstructor
public class JwtAccessTokenCheckAndSaveUserInfoFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain chain) throws ServletException, IOException {

        String token = getTokenFromRequest(request);  // Authorization 헤더에서 "Bearer " 추출

        if (token == null) {          // 토큰 없으면 통과
            chain.doFilter(request, response);
            return;
        }

        String tokenType = jwtUtil.getTokenType(token);
        if ("refresh".equals(tokenType)) {   // NPE 방지: tokenType이 null일 수 있음 (변조된 토큰 등)
            chain.doFilter(request, response);
            return;
        }

        // access token 만료 시
        // 만료된 토큰은 종류(access)를 읽을 수 있지만, 위조되거나 깨진 토큰은 읽을 수 없어 null이다
        if (!jwtUtil.validateToken(token)) {
            request.setAttribute("ERROR_CAUSE", tokenType == null ? "토큰무효" : "토큰만료");
            chain.doFilter(request, response);   // 인증필요한 url이면 → security가 authenticationException 발생
            return;
        }

        // ✅ 유효한 access token → SecurityContext에 인증정보 저장 → 로그인 상태!
        String username = jwtUtil.extractUsername(token);
        UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            // 토큰은 유효하지만 탈퇴 등으로 사용자가 없는 경우 → 잡지 않으면 500이 된다
            chain.doFilter(request, response);
            return;
        }
        UsernamePasswordAuthenticationToken authenticationToken =
            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        chain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
```

---

## 5. Refresh Token 관리

### 토큰 재발급 (RefreshController)

```java
@RestController
@RequestMapping("/api/refresh")
@RequiredArgsConstructor
public class RefreshController {

    private final JwtUtil jwtUtil;
    private final RefreshService refreshService;

    @PostMapping("/reissue")
    public ResponseEntity<?> refreshAccessToken(@RequestHeader("Authorization") String refreshToken) {
        // 토큰 검사 필터와 똑같은 방식으로 접두어 확인 후 잘라낸다.
        // (replace는 문자열 어디에 있든 지워버려서 토큰이 망가질 수 있고, Bearer 없이 와도 그냥 통과한다)
        if (refreshToken == null || !refreshToken.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Refresh Token required"));
        }
        String token = refreshToken.substring(7);

        // 폐기된 토큰인지 DB 검증 (로그아웃 or 탈취된 토큰)
        if (!refreshService.existsByToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Refresh Token discarded"));
        }

        // 만료 검증 (삭제 전에 먼저 검증)
        if (!jwtUtil.validateToken(token)) {
            refreshService.deleteRefresh(token);  // 만료된 토큰도 DB에서 정리
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Refresh Token expired"));
        }

        String username = jwtUtil.extractUsername(token);
        String newAccessToken = jwtUtil.createAccessToken(username);
        String newRefreshToken = jwtUtil.createRefreshToken(username);

        // 기존 refresh 토큰을 폐기하고 새 토큰으로 교체 (Rotation). 이미 쓰인 토큰이면 false
        if (!refreshService.rotate(token, newRefreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", "Refresh Token discarded"));
        }
        return ResponseEntity.ok(Map.of("access_token", newAccessToken, "refresh_token", newRefreshToken));
    }
}
```

> **왜 `rotate()` 하나로 묶었나?** 삭제와 저장을 따로 호출하면 두 가지 문제가 생긴다.
> 1. **같은 토큰으로 동시에 요청하면 둘 다 성공한다.** 둘 다 "DB에 있네" 확인을 통과한 뒤 각자 새 토큰을 받는다. "한 번 쓰면 폐기"라는 규칙이 깨진다.
> 2. **삭제는 됐는데 저장이 실패하면** 사용자는 아무 잘못 없이 로그아웃된다.
>
> `deleteByTokenAndCount()`는 `delete` 쿼리를 바로 실행하고 **실제로 지운 행 수**를 돌려준다. DB는 같은 행을 한 번만 지울 수 있으므로
> 동시에 와도 1을 받는 쪽은 하나뿐이고, 나머지는 0을 받아 `Refresh Token discarded`로 끝난다.

### 로그아웃 (LogoutController)

```java
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LogoutController {
    private final RefreshService refreshService;
    private final JwtUtil jwtUtil;

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("RefreshToken") String refreshToken,
        @AuthenticationPrincipal CustomUserAccount customUserAccount) {

        // 남의 refresh 토큰을 지우지 못하도록, 토큰의 주인과 인증된 사용자가 같은지 확인
        if (!jwtUtil.validateToken(refreshToken) || !"refresh".equals(jwtUtil.getTokenType(refreshToken))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Refresh Token invalid"));
        }
        if (!jwtUtil.extractUsername(refreshToken).equals(customUserAccount.getUsername())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "본인의 Refresh Token이 아닙니다."));
        }

        refreshService.deleteRefresh(refreshToken);  // DB에서 refresh token 삭제 → 재발급 불가
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }
}
```

> 로그아웃 시 서버 DB에서 Refresh Token을 삭제하여 해당 토큰으로 재발급이 불가능해진다.  
> 클라이언트 측에서도 저장된 Access Token, Refresh Token을 삭제해야 한다.

> **토큰 주인 확인이 왜 필요한가** — 헤더로 받은 refresh 토큰을 검증 없이 지우면,  
> 로그인한 사람이 **남의 refresh 토큰 문자열을 넣어 다른 사용자를 강제 로그아웃**시킬 수 있다.  
> 그래서 토큰이 유효한지 + 토큰의 username이 지금 인증된 사용자와 같은지 본 뒤 삭제한다.

> **헤더 규칙 주의 (초심자 혼동 포인트)** — refresh token을 넘기는 방식이 API마다 다르다.  
> - `POST /api/refresh/reissue` : `Authorization: Bearer <refreshToken>` (인증 불필요)  
> - `POST /api/logout` : **인증 필요**(`authenticated()`)라서 헤더 2개를 함께 보내야 한다.  
>   - `Authorization: Bearer <accessToken>` — 로그인 상태 인증용  
>   - `RefreshToken: <refreshToken>` — 삭제할 refresh token (Bearer 없이 raw 토큰)

### RefreshService

```java
@Service
@RequiredArgsConstructor
public class RefreshService {
    private final RefreshRepository refreshRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Transactional(readOnly = true)
    public boolean existsByToken(String token) {
        return refreshRepository.findByToken(token) != null;
    }

    @Transactional
    public void saveRefresh(String token) {
        RefreshEntity refreshEntity = new RefreshEntity();
        String username = jwtUtil.extractUsername(token);
        refreshEntity.setUserEntity(userRepository.findByUsername(username));
        refreshEntity.setToken(token);
        refreshRepository.save(refreshEntity);
    }

    // 토큰 교체(Rotation): 기존 토큰 삭제와 새 토큰 저장을 한 트랜잭션으로 묶는다
    @Transactional
    public boolean rotate(String oldToken, String newToken) {
        if (refreshRepository.deleteByTokenAndCount(oldToken) == 0) {
            return false;   // 이미 다른 요청이 사용한 토큰
        }
        saveRefresh(newToken);
        return true;
    }

    @Transactional
    public void deleteRefresh(String token) {
        refreshRepository.deleteByToken(token);
    }
}
```

---

## 6. 통합 인증 객체 (CustomUserAccount)

카카오로그인이든 구글로그인이든 폼로그인이든 **같은 UserEntity로 DB에 저장**하여 동일한 서비스를 제공한다.  
**Entity는 Service 계층까지만 사용**하고, CustomUserAccount는 `UserDTO`를 통해 정보를 보관한다.

**UserDTO** — Entity → DTO 변환 메소드는 DTO측에서 (`from()`)

```java
@Getter
@Builder
public class UserDTO {
    private final String username;
    private final String password;
    private final String email;
    private final String nickname;
    private final String provider;
    private final String roles;    // "USER" or "USER,ADMIN"

    // Entity → DTO 변환메소드는 DTO측에서
    public static UserDTO from(UserEntity entity) {
        return UserDTO.builder()
            .username(entity.getUsername())
            .password(entity.getPassword())
            .email(entity.getEmail())
            .nickname(entity.getNickname())
            .provider(entity.getProvider())
            .roles(entity.getRoles())
            .build();
    }
}
```

**CustomUserAccount** — `UserDTO`를 감싸서 UserDetails + OAuth2User 통합

```java
public class CustomUserAccount implements UserDetails, OAuth2User {
    private final UserDTO userDTO;  // Entity 대신 DTO 사용 (Entity는 Service 계층까지만)
    private final Map<String, Object> attributes; // OAuth2 로그인 시 provider로부터 받은 원본 정보

    public CustomUserAccount(UserDTO userDTO) {                                   // 일반 로그인
        this.userDTO = userDTO;
        this.attributes = null;
    }
    public CustomUserAccount(UserDTO userDTO, Map<String, Object> attributes) {   // OAuth2 로그인
        this.userDTO = userDTO;
        this.attributes = attributes;
    }

    // UserDetails
    @Override public String getUsername() { return userDTO.getUsername(); }
    @Override public String getPassword() { return userDTO.getPassword(); }

    // UserDetails + OAuth2User 공통
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String roles = userDTO.getRoles();
        if (roles == null || roles.isBlank()) { return Collections.emptyList(); }
        return Arrays.stream(roles.split(","))
            .map(String::trim)
            .map(SimpleGrantedAuthority::new)
            .toList();
    }

    // OAuth2User
    @Override public Map<String, Object> getAttributes() { return attributes; }

    /**
     * OAuth2User는 사용자를 getName()으로 식별하지만,
     * 통합 User 객체를 사용하기 때문에 UserDetails와 맞춰줌.
     */
    @Override public String getName() { return getUsername(); }

    // 편의 메소드
    public String getEmail() { return userDTO.getEmail(); }
    public String getNickname() { return userDTO.getNickname(); }
    public String getProvider() { return userDTO.getProvider(); }
}
```

Service에서 사용 예:
```java
// CustomUserDetailsService
return new CustomUserAccount(UserDTO.from(userData));

// CustomOAuth2UserService
return new CustomUserAccount(UserDTO.from(user), attributes);
```

---

## 7. SecurityConfig 전체

```java
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService customUserDetailsService;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final AuthenticationConfiguration authenticationConfiguration;
    private final RefreshService refreshService;
    private final AuthorizationRequestRepository authorizationRequestRepository;
    private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

    // PasswordEncoder Bean은 PasswordEncoderConfig에 따로 둔다. 여기 두면
    // SecurityConfig → CustomOAuth2UserService → PasswordEncoder → SecurityConfig 순환참조로 기동이 실패한다.

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http  // 내부 H2 DB 확인용
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/h2-console/**").permitAll())
            // H2 콘솔 CSRF는 아래에서 전체 disable하므로 별도 설정 불필요
            .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        http  // 기본 session방식 관련 전부 비활성화
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(form -> form.disable())
            .logout(logout -> logout.disable())
            .httpBasic(basic -> basic.disable());

        http  // 경로와 인증/인가 설정
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()   // ✅ 예외→/error 포워드가 401로 가려지지 않도록
                .requestMatchers("/login", "/api/join", "/api/refresh/reissue", "/custom-oauth2/login/**").permitAll()
                .requestMatchers("/api/my/info", "/api/logout").authenticated()
                .anyRequest().authenticated()   // ✅ 나머지 URL의 기본값을 눈에 보이게 명시
            );

        http.oauth2Login(oauth2 -> oauth2  // ✅ OAuth2 로그인 설정
            .authorizationEndpoint(authEndpoint -> authEndpoint
                .authorizationRequestRepository(authorizationRequestRepository))
            .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
            .successHandler(oAuth2LoginSuccessHandler)
            .failureHandler((request, response, exception) -> {
                exception.printStackTrace();
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            })
        );

        http  // 필터
            .userDetailsService(customUserDetailsService)
            .addFilterAt(
                new JwtLoginFilter(authenticationConfiguration.getAuthenticationManager(), jwtUtil, refreshService),
                UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(
                new JwtAccessTokenCheckAndSaveUserInfoFilter(jwtUtil, customUserDetailsService),
                UsernamePasswordAuthenticationFilter.class);

        http  // 예외 처리
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    String errorCause =
                        request.getAttribute("ERROR_CAUSE") != null
                            ? (String) request.getAttribute("ERROR_CAUSE") : null;
                    // access token 없이 인증 필요한 곳 접근
                    if (errorCause == null) {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"error\": \"인증이 필요합니다.\"}");
                        return;
                    }
                    if (errorCause.equals("토큰무효")) {   // 위조되거나 깨진 토큰
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"error\": \"Access Token invalid\"}");
                        return;
                    }
                    if (errorCause.equals("토큰만료")) {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"error\": \"Access Token expired\"}");
                        return;
                    }
                    // 로그인실패(아이디/비번 틀림)는 JwtLoginFilter가 직접 응답하므로 여기로 오지 않는다.
                })
            );
        return http.build();
    }
}
```

> **`anyRequest()`로 마무리하는 습관** — Spring Security 6의 `authorizeHttpRequests`는 어떤 `requestMatchers`에도 매칭되지 않으면 **그 요청을 거부(deny)** 한다.  
> (`RequestMatcherDelegatingAuthorizationManager`가 매칭되는 규칙을 못 찾으면 `Denying request since did not find matching RequestMatcher` 로그를 남기고 접근을 막는다.)  
> 즉 "안 적으면 열린다"가 아니라 **"안 적으면 막힌다"** 이다. 문제는 이때 나가는 응답이 *의도한 규칙*이 아니라 *암묵적 기본값*이라는 점이다.  
> 나중에 `/api/admin/...` 같은 컨트롤러를 추가했는데 인가 규칙을 깜빡하면, 로그인한 사용자에게도 막혀 원인을 찾기 어려운 403/401을 만나게 된다.  
> 그래서 인가 블록 마지막에 `.anyRequest().authenticated()`(또는 `.denyAll()`, `.permitAll()`)로 **기본값을 눈에 보이게 못 박아 두는 것**이 좋다. 동작이 설정 파일만 보고 읽히기 때문이다.  
> 단, 기본값을 `authenticated()`로 두면 **존재하지 않거나 오타난 URL**도 토큰 없이 접근하면 404가 아니라 **401(인증 필요)** 로 응답된다는 점은 알아두자.

> **`dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()`은 왜 넣나?**  
> Spring Security 6의 인가필터는 **ERROR 디스패치**(컨트롤러 예외 → `/error` 포워드)에도 적용된다.  
> 그런데 우리 JWT 필터는 `OncePerRequestFilter`라 ERROR 디스패치에서는 재실행되지 않아 SecurityContext가 비어 있다.  
> 이때 `anyRequest().authenticated()`가 `/error`까지 막아버리면 **실제 500 에러가 401로 가려진다.**  
> 그래서 ERROR 디스패치는 허용해, 예외 응답이 원래 상태코드로 나가게 한다.

---

## 8. 실행결과

### 8-1. 로그인 페이지 요청 → authorizationURL 응답

![authorizationURL 응답](spring_csr_jwt_oauth2_images/jwt설명2/img_3.png)

`/custom-oauth2/login/kakao`로 요청하면 authorizationURL을 응답받는다.

### 8-2. authorizationURL로 카카오 로그인 페이지

![카카오 로그인 페이지](spring_csr_jwt_oauth2_images/jwt설명2/img_4.png)

authorizationURL로 요청하면 카카오 로그인 화면이 나온다.

> ⚠️ **8-1과 8-2는 같은 브라우저에서 해야 한다.** 8-1의 응답과 함께 `oauth2_state` 쿠키가 저장되고, 로그인을 마치고 돌아올 때 이 쿠키를 확인하기 때문이다.
> 위 그림처럼 Postman으로 URL만 받아 브라우저에 붙여 넣으면 쿠키가 없어 **401**이 난다. 브라우저 주소창에서 `http://localhost:8080/custom-oauth2/login/kakao`를 열고, 응답에 나온 URL로 이동하면 된다.

### 8-3. 로그인 → redirect-uri → JWT 발급

![서버 로그 — redirect-uri로 인가코드(code) 수신](spring_csr_jwt_oauth2_images/jwt설명2/img_5.png)

브라우저는 로그인 후 자동으로 redirect-uri(`/login/oauth2/code/kakao?code=...`)로 요청한다.  
**이 요청을 받는 순간** 서버에서는 카카오 인증서버 + 리소스서버 요청 → DB 저장 → JWT 발급까지 전부 처리한다.

### 8-4. Access Token으로 API 요청

발급받은 access token을 `Authorization: Bearer <accessToken>` 헤더에 담아 `/api/my/info`에 요청하면 내 정보를 확인할 수 있다.

현재 `MainController`는 아래처럼 **JSON**으로 응답한다. (보안상 password는 응답에 포함하지 않는다)

```json
{
  "username": "kakao1234567890",
  "email": "hong@example.com",
  "nickname": "홍길동",
  "roles": ["USER"]
}
```

이후 토큰 만료, refresh token 재발급 등은 **일반 회원과 완전히 동일하게 처리**된다.

---

## 9. API 요약

| API | Method | 설명 | 인증 |
|-----|--------|------|------|
| `/api/join` | POST | 회원가입 | ❌ |
| `/login` | POST | 일반 로그인 (ID/PW) → JWT 발급 | ❌ |
| `/custom-oauth2/login/kakao` | GET | 카카오 OAuth2 로그인 시작 → authorizationURL 응답 | ❌ |
| `/custom-oauth2/login/google` | GET | 구글 OAuth2 로그인 시작 → authorizationURL 응답 | ❌ |
| `/login/oauth2/code/kakao` | GET | 카카오 redirect-uri (Security 자동 처리) → JWT 발급 | ❌ |
| `/login/oauth2/code/google` | GET | 구글 redirect-uri (Security 자동 처리) → JWT 발급 | ❌ |
| `/api/refresh/reissue` | POST | Access Token 재발급 (Refresh Token 필요) | ❌ |
| `/api/my/info` | GET | 내 정보 조회 | ✅ |
| `/api/logout` | POST | 로그아웃 (Refresh Token 폐기) | ✅ |

주요 실패 응답 (형식은 모두 `{"error": "..."}`)

| 상황 | 상태코드 | 응답 |
|------|----------|------|
| 회원가입 — 이미 있는 아이디, 소셜 회원 형식(`kakao123…`)의 아이디 | 409 | `{"error": "사용할 수 없는 ID입니다."}` |
| 로그인 — 아이디/비번 틀림 | 401 | `{"error": "아이디 비번 틀림."}` |
| 인증 필요한 곳에 토큰 없이 접근 | 401 | `{"error": "인증이 필요합니다."}` |
| Access Token 만료 | 401 | `{"error": "Access Token expired"}` |
| Access Token 위조·훼손 | 401 | `{"error": "Access Token invalid"}` |
| Refresh Token 폐기됨/만료 | 401 | `{"error": "Refresh Token discarded"}` / `{"error": "Refresh Token expired"}` |
| 로그아웃 — 내 토큰이 아님 | 403 | `{"error": "본인의 Refresh Token이 아닙니다."}` |

---

## 10. 참고사항

### 토큰 노출 주의
> 이 프로젝트에서는 Postman과 브라우저로 테스트하기 때문에  
> 응답 본문(JSON)에 access_token과 refresh_token이 그대로 찍혀 화면에 노출된다.  
> **실제 서비스에서 클라이언트가 브라우저(CSR 웹앱)일 때는 토큰을 `HttpOnly` 쿠키로 내려주는 방법**을 많이 쓴다.  
> `HttpOnly` 쿠키는 **자바스크립트(`document.cookie`)로 읽을 수 없어서**, XSS(악성 스크립트 삽입) 공격이 성공해도  
> 스크립트가 토큰 값을 훔쳐 외부로 보낼 수 없다. 브라우저가 요청에 자동으로 실어 보내주기만 한다.  
> (대신 쿠키는 자동 전송되므로 CSRF 대비가 필요하고, `Secure`·`SameSite` 설정을 같이 챙겨야 한다.  
>  즉 "쿠키에 넣으면 안전"이 아니라 **"JS로 못 읽게 만들어 XSS 탈취를 막는다"** 가 핵심이다.)

클라이언트 종류에 따라 OAuth2LoginSuccessHandler에서 분기 처리:

```java
@Override
public void onAuthenticationSuccess(...) {
    if (브라우저라면) {
        // 쿠키에 token 감추기
        return;
    }
    if (앱이라면) {
        response.setContentType("application/json");
        response.getWriter().write(new ObjectMapper().writeValueAsString(
            Map.of("access_token", accessToken, "refresh_token", refreshToken)
        ));
        return;
    }
}
```

### CORS 설정

프론트/백엔드 분리(CSR) 환경에서는 **CORS 설정이 필수**이다.  
이 프로젝트에서는 생략되어 있지만, 실제 서비스에서는 SecurityConfig 또는 별도 CorsConfig에서  
프론트엔드 도메인을 허용해야 한다.

### Access Token 무효화 한계

현재 로그아웃은 **Refresh Token만 DB에서 삭제**한다.  
이미 발급된 Access Token은 만료될 때까지 여전히 유효하다. (JWT의 근본적 한계)  
보안이 중요한 서비스에서는:
- Access Token **블랙리스트** (Redis 등)
- Access Token **만료시간을 매우 짧게** 설정

등의 추가 대책이 필요하다. (현재는 테스트용 1분이므로 큰 문제는 아님)

