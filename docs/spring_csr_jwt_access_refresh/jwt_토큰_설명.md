---
layout: default
title: jwt 토큰 설명
---

# JWT 토큰 인증방식 (Access Token + Refresh Token)

전체코드 : [`spring_csr_jwt_access_refresh/`](https://github.com/gks930620/ch_lecture/tree/master/spring_csr_jwt_access_refresh) (이 저장소의 프로젝트 폴더)

---

## 1. JWT를 이용한 토큰인증방식

JWT라는 거는 **JSON Web Token**의 약자로서 토큰의 하나의 형식 또는 종류라 할 수 있다.  
토큰인증방식을 꼭 JWT를 쓸 필요는 없지만 JWT가 많이 쓰인다.  
토큰인증방식은 다음과 같은 방식으로 진행된다.

1. 사용자가 로그인하면 JWT를 발급
2. 이후 요청마다 JWT를 HTTP Header에 포함 (`Authorization: Bearer <토큰>`)
3. 서버는 토큰을 검증하여 사용자를 인증

토큰이라고 하면 그냥 긴 랜덤 문자열 같지만, JWT는 **점(.)으로 나뉜 세 토막**에 의미가 들어 있다.  
아래는 이 프로젝트가 실제로 발급하는 access token을 뜯어본 그림이다. (코드는 7장 JwtUtil에서 본다)

![JWT 구조 — Header.Payload.Signature](spring_csr_jwt_access_refresh_images/jwt-structure.svg)

---

## 2. 토큰인증방식이 필요한 이유

기존의 세션방식 말고 왜 토큰인증방식이 필요한가?

### 2-1. 서버확장성

세션방식은 사용자 수가 많아질수록 서버의 세션 메모리 부담이 증가하고  
하나의 서버가 세션을 관리하는 세션방식에서 여러대의 서버로 확장하는 경우 세션관리를 위한  
별도의 방법(세션 클러스터링 등)이 필요하게 됨.

토큰인증방식에서는 사용자가 많아져도 사용자가 토큰을 가지고 있기때문에 서버의 메모리 부담이 없음.  
또 서버가 여러개여도 서버는 토큰을 검증하기만 하면 됨.

### 2-2. API 서버와 클라이언트 분리

API서버와 클라이언트가 분리된 환경(React, Vue 등)에서 인증을 적용할 때  
세션방식보다 토큰방식이 적합함.  
(JWT는 토큰을 HTTP 헤더에 담아 보내므로, 쿠키 기반 인증에서 겪는 SameSite·자격증명(withCredentials) 같은 제약에서 자유롭다.  
 단, 출처(origin)가 다르면 CORS 정책 자체는 그대로 적용되고, 커스텀 `Authorization` 헤더는 오히려 preflight 요청을 유발할 수 있다.  
 즉 "CORS를 안 받는다"가 아니라 "쿠키 정책에 얽매이지 않는다"가 정확한 표현이다.)

또 API 서버가 분리되었기 때문에 웹 뿐만 아니라 모바일 앱, 외부API 서비스 등  
여러 클라이언트에서도 인증을 쉽게 할 수 있음.

---

## 3. Access Token과 Refresh Token

기본적으로 토큰인증방식에서 JWT는 토큰의 형식/종류이다.  
이 JWT를 가지고 토큰인증방식에서 **access token** 역할과 **refresh token** 역할을 부여한다.

- **access token** : username을 포함하고 있는 토큰.  
  클라이언트는 매 요청마다 access token을 서버에 보내 인증된 사용자라는 걸 알린다.  
  (이 프로젝트는 매 요청마다 토큰의 username으로 DB를 조회해 사용자 정보를 구성한다.)  
  기본적으로 **30분**의 만료기간을 갖는다.

  > 참고: "매 요청마다 DB 조회"는 JWT의 필수 규칙이 아니라 **구현 선택**이다.  
  > 토큰 클레임(username, roles 등)만으로 인증 정보를 구성해 DB 조회를 생략하는 방식도 흔하다.  
  > 이 프로젝트는 항상 최신 사용자 정보를 쓰기 위해 매 요청 DB 조회 방식을 택했다.

- **refresh token** : access token을 재발급하는 용도로만 쓰이며 보통 **7일 or 30일**의 만료기간을 갖는다.  
  refresh token조차 만료된다면 클라이언트는 다시 로그인을 해야한다.

이 30분과 7일이라는건 **보안과 사용자 편의성 간의 균형** 때문이다.  
30분마다 재로그인을 하는건 불편, 그렇다고 7일동안 사용자 정보가 포함된 토큰을 사용한다면 보안위험.  
(물론 access token이 탈취된 30분 동안은 위험함)  
그래서 사용자 정보는 30분으로 제한하고 7일동안은 로그인을 보장하기 위한 refresh token을 병행하게 됨.

refresh token은 토큰인증방식의 stateless를 보완하기 위해 예외적으로  
**서버가 DB 등에 저장 + 클라이언트에도 저장**함 (저장 방법은 클라이언트마다 다름).  
access token이 만료되었을 때  
클라이언트는 refresh token을 다시 서버에 보내고 서버는 DB의 refresh token과 비교 후 같다면  
로그인 없이 다시 access token을 재발급 함.

---

## 4. 동작방식

### 로그인 시도
![로그인 시도](spring_csr_jwt_access_refresh_images/동작방식설명/img.png)

### 로그인 시도 후 인증된 사용자 요청
![인증된 사용자 요청](spring_csr_jwt_access_refresh_images/동작방식설명/img_1.png)

클라이언트는 로그인 필요한 곳에 access token을 포함해 요청하게 된다.

### access token 만료 후 요청
![access token 만료 후 요청](spring_csr_jwt_access_refresh_images/동작방식설명/img_2.png)

클라이언트는 access token이 만료된 줄 모르고 access token을 가지고 요청한다.  
서버는 access token 검사 후 만료됐다는 사실을 클라이언트에 전달한다.

### refresh token으로 재발급
![refresh token 전달](spring_csr_jwt_access_refresh_images/동작방식설명/img_3.png)

이후 클라이언트는 기존의 access token은 버리고, 새롭게 받은 access token으로 다시  
인증된 사용자 요청을 하게 된다.

### 만료된 refresh token 전달
![만료된 refresh token 전달](spring_csr_jwt_access_refresh_images/동작방식설명/img_4.png)

클라이언트는 refresh token가 만료된줄 모르고 access token 재발급을 시도한다.  
서버는 클라이언트에게 refresh token이 만료됐다는 사실을 전달한다.  
이후 **클라이언트는 다시 로그인을 시도**하면 된다.

### 클라이언트와 API서버

클라이언트와 API서버를 분리했을 때 서버는 각각의 요청에 맞게 잘 처리하면 되고  
redirect 등을 통해 클라이언트가 어떻게 재요청하는지는 신경쓰지 않아도 된다.  
**서버입장에서는 위의 동작방식에서의 모든 요청을 각각 처리할 뿐**이다.

---

## 5. 프로젝트 세팅

https://start.spring.io/ 에서 프로젝트를 생성합니다.  
필요한 library는  
Spring Data JDBC, H2 Database, Spring Data JPA, Spring Web, Thymeleaf,  
Spring Boot Devtools, Lombok, Spring Security 입니다.

jwt, dotenv(.env 환경변수 설정) 라이브러리는 build.gradle에 직접 추가합니다.

> 참고: 이 예제가 **실제로 쓰는 핵심**은 Spring Security · Spring Data JPA · Spring Web · JWT(jjwt) · dotenv, 그리고 개발용 H2 DB다.  
> 위 목록의 Thymeleaf · Spring Data JDBC 등은 start.spring.io 기본 선택이 남은 것으로 **이 예제에서는 실제로 쓰이지 않는다**(CSR + API 서버라 뷰 템플릿 불필요). 있어도 동작에는 문제 없다.

```groovy
implementation 'io.jsonwebtoken:jjwt-api:0.12.3'
implementation 'io.jsonwebtoken:jjwt-impl:0.12.3'
implementation 'io.jsonwebtoken:jjwt-jackson:0.12.3'

implementation 'io.github.cdimascio:dotenv-java:2.2.0'
```

### application.yml

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:security
    driver-class-name: org.h2.Driver
    username: sa
    password:
  jpa:
    hibernate:
      ddl-auto: create
    properties:
      hibernate:
        show_sql: true
        format_sql: true
        default_batch_fetch_size: 100
    open-in-view: false
  devtools:
    livereload:
      enabled: true
    restart:
      enabled: true
  thymeleaf:
    cache: false

jwt:
  secret : ${JWT_SECRET_KEY}
    #키는 길이만 충분하고 노출되지만 않으면 됨.
  expiration_access: 60000   #1분 테스트용
  expiration_refresh : 300000   #테스트용 5분

logging:
  level:
    org.hibernate.SQL: debug
    org.hibernate.type: trace
    org.springframework.security : DEBUG
```

> 참고: 설정 키는 **실제로 존재하는 것만** 적는 습관을 들이자.  
> 예를 들어 `spring.devtools` 아래에 `freemarker.cache` 같은 키를 적어도 Spring은 그런 키를 읽지 않아 **아무 일도 일어나지 않는다**(no-op).  
> 템플릿 캐시를 끄는 진짜 키는 `spring.thymeleaf.cache` / `spring.freemarker.cache`처럼 `spring` 바로 아래에 있다.

> 참고(보안 습관): `jwt.secret`은 `.env`의 `JWT_SECRET_KEY`에서 읽어온다.  
> 이 프로젝트의 `.env`는 이미 레포 루트 `.gitignore`의 `.env` 규칙으로 저장소에서 제외되어 있다(git에 올라가지 않음).  
> 이렇게 **비밀키가 담긴 `.env`는 저장소에 올리지 않는 것**이 실서비스에서도 지켜야 할 원칙이다.  
> (키는 32바이트 이상이어야 한다. `signWith(key)`는 키 길이에 맞는 알고리즘을 고른다 — 32바이트부터 HS256, 48바이트부터 HS384, 64바이트부터 HS512)

---

## 6. 회원가입 및 Security 기본 세팅

회원가입, 로그인 판단(CustomUserDetailsService), security 사용자 정보 등은 기존 security 방식과 동일하다.  
JWT에서 달라지는 부분은 로그인 성공/실패 처리, 매 요청마다 토큰 검증 부분이다.

### JoinDTO

```java
@Setter
@Getter
public class JoinDTO {
    private String username;
    private String password;
}
```

### UserEntity

```java
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username;

    private String password;

    // "USER" 처럼 한 개, 여러 개면 "USER,ADMIN" 처럼 콤마로 구분해 한 컬럼에 저장한다.
    // (List<String>를 @Entity 필드에 매핑 없이 그냥 둬도 앱은 뜬다. 대신 Hibernate가 그 필드를
    //  자바 직렬화해서 BLOB(varbinary) 컬럼 하나에 통째로 밀어 넣는다 → 의도치 않게
    //  DB에 0xACED0005... 바이너리로 저장되어 SQL로 조회·검색·수정이 불가능해진다.
    //  List로 제대로 쓰려면 @ElementCollection 등 매핑이 별도로 필요하다.
    //  여기서는 간단히 String으로 저장 후 split한다.)
    private String roles;
}
```

> **왜 `List<String>`을 그냥 두면 안 되나 (자주 나오는 오해)**
>
> "앱이 아예 안 뜬다"고 알고 있는 경우가 많은데 사실이 아니다.
> `List`(정확히는 `Serializable`)는 Hibernate가 **자바 직렬화 → varbinary 컬럼**으로 매핑할 수 있어서 기동은 된다.
> 문제는 저장된 모양이다. DB를 열어 보면 값이 `0xACED0005...`(자바 직렬화 헤더)로 시작하는 바이너리라
> `WHERE roles = 'ADMIN'` 같은 조회도, DB 툴에서 값을 고치는 것도 할 수 없다. 자바 밖에서는 아무 의미 없는 덩어리다.
>
> 그래서 권한처럼 **DB에서 읽고 검색해야 하는 값**은 다음 중 하나로 매핑해야 한다.
>
> | 방법 | 저장 모양 | 언제 |
> |---|---|---|
> | `String` + 콤마 구분 (이 프로젝트) | `USER,ADMIN` 한 컬럼 | 권한이 몇 개 안 되고 단순할 때 |
> | `@ElementCollection` + `@CollectionTable` | `user_roles` 별도 테이블에 행으로 | 권한 단위로 조회·조인이 필요할 때 |
> | `@Convert` (AttributeConverter) | 원하는 문자열 규칙대로 한 컬럼 | 변환 규칙을 직접 정하고 싶을 때 |
>
> ```java
> // @ElementCollection 예시 — user_roles 테이블에 (user_id, role) 행으로 풀어서 저장된다
> @ElementCollection(fetch = FetchType.EAGER)
> @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
> @Column(name = "role")
> private List<String> roles = new ArrayList<>();
> ```

### RefreshEntity

refresh token은 서버 DB에 저장해야 한다.

```java
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RefreshEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private UserEntity userEntity;

    @Column(unique = true, length = 512)  // 기본값 255로는 아이디나 키가 길 때 토큰이 잘릴 수 있다
    private String token;
}
```

### CustomUserAccount (security에서 사용자정보로 사용할 객체)

UserEntity는 roles를 `"USER,ADMIN"` 처럼 **문자열 한 개**로 저장하므로,  
CustomUserAccount를 만들 때 콤마로 잘라(`split`) `List<String>`로 바꿔준다.  
정적 팩토리 메서드 `from(UserEntity)`에서 이 변환을 처리한다.

```java
@Getter
public class CustomUserAccount implements UserDetails {

    private final String username;
    private final String password;
    private final List<String> roles;

    private CustomUserAccount(String username, String password, List<String> roles) {
        this.username = username;
        this.password = password;
        this.roles = roles;
    }

    // Entity → CustomUserAccount 변환. roles 문자열을 콤마로 split
    public static CustomUserAccount from(UserEntity userEntity) {
        List<String> roleList = (userEntity.getRoles() == null || userEntity.getRoles().isBlank())
            ? Collections.emptyList()
            : Arrays.stream(userEntity.getRoles().split(","))
                .map(String::trim)
                .toList();

        return new CustomUserAccount(
            userEntity.getUsername(),
            userEntity.getPassword(),
            roleList
        );
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
            .map(SimpleGrantedAuthority::new)
            .toList();
    }
}
```

### UserRepository / RefreshRepository

```java
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    UserEntity findByUsername(String username);
}
```

```java
public interface RefreshRepository extends JpaRepository<RefreshEntity, Long> {
    public void deleteByToken(String token);
    public RefreshEntity findByToken(String token);

    // 삭제한 행 수를 돌려준다 (동시에 요청해도 1을 받는 쪽은 하나뿐)
    @Modifying
    @Query("delete from RefreshEntity r where r.token = :token")
    int deleteByTokenAndCount(@Param("token") String token);
}
```

### JoinService

```java
@Service
@RequiredArgsConstructor
public class JoinService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    // 가입 성공이면 true, 이미 있는 아이디면 false (컨트롤러가 이 결과로 응답을 구분한다)
    public boolean joinProcess(JoinDTO joinDTO) {
        UserEntity find = userRepository.findByUsername(joinDTO.getUsername());
        if (find != null) {
            return false;   // 중복 아이디 → 컨트롤러가 409로 응답
        }
        UserEntity user = new UserEntity();
        user.setUsername(joinDTO.getUsername());
        user.setPassword(passwordEncoder.encode(joinDTO.getPassword()));  // 저장 시 반드시 encoding
        user.setRoles("USER");   // 여러 개면 "USER,ADMIN" 형태의 문자열로 저장
        userRepository.save(user);
        return true;
    }
}
```

> **중복 아이디를 성공이라고 답하면 안 된다** — 예전 코드는 중복이어도 콘솔에만 출력하고 조용히 리턴해서,  
> 클라이언트는 가입이 안 됐는데도 "회원가입 완료!"를 받았다. 서버 콘솔은 사용자가 볼 수 없다.  
> **결과를 만든 쪽(Service)이 성공/실패를 알려주고, 응답을 만드는 쪽(Controller)이 상태코드로 구분**하는 것이 기본이다.

### CustomUserDetailsService

```java
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity userData = userRepository.findByUsername(username);
        if (userData != null) {
            return CustomUserAccount.from(userData);   // 정적 팩토리로 변환 (roles split)
        }
        throw new UsernameNotFoundException(username + "에 대한 회원정보가 없습니다.");
    }
}
```

### JoinController / MainController

```java
@Controller
@RequestMapping("/api/join")
@RequiredArgsConstructor
public class JoinController {
    private final JoinService joinService;

    @ResponseBody
    @PostMapping
    public ResponseEntity<?> joinPost(@RequestBody JoinDTO joinDTO) {
        boolean joined = joinService.joinProcess(joinDTO);
        if (!joined) {   // 중복 아이디 → 409 Conflict + 다른 에러 응답과 같은 {"error": "..."} 형식
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                Map.of("error", "이미 있는 ID입니다."));
        }
        return ResponseEntity.ok("회원가입 완료!");
    }
}
```

| 상황 | 상태코드 | 응답 |
|------|----------|------|
| 가입 성공 | 200 | `회원가입 완료!` |
| 이미 있는 아이디 | 409 Conflict | `{"error": "이미 있는 ID입니다."}` |

CSR(프론트 분리) + API 서버 방식이므로 HTML이 아니라 **JSON**으로 응답한다.  
조회만 하는 요청이라 `@GetMapping`을 쓴다.

```java
@RestController
@RequestMapping("/api")
public class MainController {

    // 로그인 후
    @GetMapping("/my/info")
    public ResponseEntity<?> myInfo(@AuthenticationPrincipal CustomUserAccount customUserAccount) {
        Map<String, Object> info = Map.of(
            "username", customUserAccount.getUsername(),
            "roles", customUserAccount.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList()
        );
        return ResponseEntity.ok(info);
    }
}
```

> 참고: 위 `JoinController`는 `@Controller` + `@ResponseBody`, `MainController`는 `@RestController`로 서로 달라 보이지만,  
> **`@RestController`는 `@Controller` + `@ResponseBody`를 합쳐 놓은 것**이라 두 방식은 사실상 같다.  
> (`@RestController`를 쓰면 클래스의 모든 메서드에 `@ResponseBody`가 자동 적용된다. 즉 메서드 반환값이 뷰 이름이 아니라 응답 본문(JSON 등)이 된다.)

---

## 7. JwtUtil

JWT 토큰 생성, 검증, 추출 기능을 제공하는 유틸 클래스.  
access token과 refresh token 두 종류를 생성하며, `token_type` 클레임으로 구분한다.

```java
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration_access}")
    private long expirationAccess;

    @Value("${jwt.expiration_refresh}")
    private long expirationRefresh;

    // 키가 짧으면 첫 로그인 때가 아니라 서버를 켤 때 바로 실패하게 한다 (WeakKeyException)
    @PostConstruct
    void validateKey() {
        getSigningKey();
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    // Access Token 생성
    public String createAccessToken(String username) {
        return Jwts.builder()
            .subject(username)
            .claim("token_type", "access")
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expirationAccess))
            .signWith(getSigningKey())
            .compact();
    }

    // Refresh Token 생성
    public String createRefreshToken(String username) {
        return Jwts.builder()
            .subject(username)
            .id(UUID.randomUUID().toString())   // jti: 토큰 고유번호
            .claim("token_type", "refresh")
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expirationRefresh))
            .signWith(getSigningKey())
            .compact();
    }

    // 토큰에서 username 추출
    public String extractUsername(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }

    // 토큰 유효성 검증 (만료되었으면 false)
    public boolean validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
            Date expiration = claims.getExpiration();
            return expiration.after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // 토큰에서 token_type 클레임 추출 (만료되었어도 추출 가능)
    public String getTokenType(String token) {
        try {
            Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
            return claims.get("token_type", String.class);
        } catch (ExpiredJwtException e) {   // 만료되었어도 token_type은 반환
            Claims claims = e.getClaims();
            return claims != null ? claims.get("token_type", String.class) : null;
        } catch (JwtException | IllegalArgumentException e) {   // 변조·잘못된 형식 등은 null 반환
            return null;
        }
    }
}
// jjwt 버전에 따라 구현방식이 다르다. 현재는 0.12.3 버전.
```

> **refresh 토큰에 `jti`(고유번호)를 넣는 이유**
>
> JWT의 발급 시각(`iat`)과 만료 시각(`exp`)은 **초 단위**다. 아이디와 시각만 넣으면, 같은 초에 만든 토큰은 글자 하나까지 똑같다.
> 로그인 버튼을 두 번 누르거나 두 기기에서 동시에 로그인하면 같은 토큰을 두 번 저장하게 되고,
> `token` 컬럼의 `unique` 제약에 걸려 **500 에러**가 난다. 매번 다른 `jti`를 넣으면 토큰도 매번 달라진다.
>
> access 토큰은 DB에 저장하지 않으므로 똑같아도 문제가 없다.

---

## 8. SecurityConfig

```java
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService customUserDetailsService;
    private final AuthenticationConfiguration authenticationConfiguration;
    private final RefreshService refreshService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http  //내부H2DB 확인용.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/h2-console/**").permitAll()
            )
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        http    //기본 session방식관련 다 X
            .csrf(csrf -> csrf.disable())
            .sessionManagement(
                session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(form -> form.disable())
            .logout(logout -> logout.disable())  //기본 로그아웃 사용X
            .httpBasic(basic -> basic.disable());

        http   //경로와 인증/인가 설정.
            .authorizeHttpRequests(auth -> auth
                // 컨트롤러 예외(500 등)로 /error 포워드 시 ERROR 디스패치엔 JWT필터가 재실행되지 않아 SecurityContext가 비어있다.
                // anyRequest().authenticated()가 이를 401로 가리지 않도록 ERROR 디스패치는 허용.
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/login", "/api/join", "/api/refresh/reissue").permitAll()
                .requestMatchers("/api/my/info", "/api/logout").authenticated()
                // 나머지 URL의 기본값을 눈에 보이게 명시
                .anyRequest().authenticated()
            );

        http          //필터
            .userDetailsService(customUserDetailsService)
            .addFilterAt(
                new JwtLoginFilter(authenticationConfiguration.getAuthenticationManager(), jwtUtil,
                    refreshService),
                UsernamePasswordAuthenticationFilter.class)  //기존 세션방식의 로그인 검증필터 대체.
            .addFilterBefore(
                new JwtAccessTokenCheckAndSaveUserInfoFilter(jwtUtil, customUserDetailsService),
                UsernamePasswordAuthenticationFilter.class);

        http
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    String errorCause =
                        request.getAttribute("ERROR_CAUSE") != null
                            ? (String) request.getAttribute("ERROR_CAUSE") : null;

                    //인증없이(access token없이) 인증필요한 곳에 접근했을 때.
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

`exceptionHandling.authenticationEntryPoint`는 **인증이 안 된 채로 인증이 필요한 곳에 접근했을 때** security가 부르는 자리다.  
이 프로젝트에서는 다음 3가지 상황이 여기로 온다:
- 토큰 없이 인증 필요한 url에 접근했을 때 → `{"error": "인증이 필요합니다."}`
- access token 만료 → `{"error": "Access Token expired"}` → 클라이언트는 refresh 토큰으로 재발급을 시도하면 된다
- 위조되거나 깨진 토큰 → `{"error": "Access Token invalid"}` → 재발급해도 소용없다

구분은 토큰 검사 필터가 `request.setAttribute("ERROR_CAUSE", ...)`로 남긴 값으로 한다.

> **로그인 실패(아이디/비번 틀림)는 왜 여기 없나?**  
> 로그인 실패는 `/login` 요청을 처리하던 `JwtLoginFilter`가 **그 자리에서 직접 401 JSON을 응답**한다(아래 9장).  
> 응답을 만들 수 있는 필터가 응답까지 끝내는 것이 흐름이 짧고 읽기 쉽다.

> **`dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()`은 왜 넣나?**  
> 컨트롤러에서 예외가 나면 서블릿 컨테이너가 `/error`로 **ERROR 디스패치**를 한 번 더 돌린다.  
> 그런데 우리 JWT 필터는 `OncePerRequestFilter`라 이때 재실행되지 않아 SecurityContext가 비어 있다.  
> 이 상태에서 `anyRequest().authenticated()`가 `/error`까지 막으면 **진짜 500 에러가 401로 둔갑**한다.  
> 그래서 ERROR 디스패치는 허용해, 예외가 원래 상태코드로 나가게 한다.

### 요청 하나가 지나가는 길

설정만 보면 흐름이 잘 안 그려진다. 아래 그림이 **9장·10장에서 볼 필터들이 어디에 끼어 있고,  
어떤 응답이 어디서 나가는지**를 한 장으로 정리한 것이다. (401이 3가지인 이유가 여기 다 있다)

![필터와 응답 지도](spring_csr_jwt_access_refresh_images/jwt-filter-map.svg)

---

## 9. 로그인 - JwtLoginFilter

![로그인시도](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img.png)

`/login`으로 요청이 오면 security는 기본적으로 `UsernamePasswordAuthenticationFilter`가 동작한다.  
이 필터를 상속받아 JWT용으로 대체한 것이 `JwtLoginFilter`이다.

- **로그인 판단**: `CustomUserDetailsService`에서 username/password 비교 (기존 security와 동일)
- **성공 시**: access token + refresh token 발급, refresh token은 DB에 저장
- **실패 시**: 이 필터가 **직접 401 + `{"error": "아이디 비번 틀림."}`** 을 응답 (entryPoint를 거치지 않는다)

```java
@RequiredArgsConstructor
public class JwtLoginFilter extends UsernamePasswordAuthenticationFilter {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final RefreshService refreshService;

    // 로그인 시도 - body에서 username, password 추출
    // (API서버 분리 방식이라 parameter가 아닌 body로 옴. 이것때문에 재정의)
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        try {
            Map<String, String> credentials = new ObjectMapper().readValue(request.getInputStream(), HashMap.class);
            String username = credentials.get("username");
            String password = credentials.get("password");

            UsernamePasswordAuthenticationToken authRequest = UsernamePasswordAuthenticationToken.unauthenticated(username, password);
            this.setDetails(request, authRequest);
            return authenticationManager.authenticate(authRequest);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to parse authentication request", e);
        }
    }

    // 로그인 성공 → access token + refresh token 발급
    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException, ServletException {
        CustomUserAccount customUserAccount = (CustomUserAccount) authResult.getPrincipal();

        String accessToken = jwtUtil.createAccessToken(customUserAccount.getUsername());
        String refreshToken = jwtUtil.createRefreshToken(customUserAccount.getUsername());

        // refresh token 저장은 Service를 통해 처리 (토큰에서 username을 추출해 저장)
        refreshService.saveRefresh(refreshToken);

        // 토큰을 응답에 포함
        response.setContentType("application/json");
        response.getWriter().write(new ObjectMapper().writeValueAsString(
            Map.of("access_token", accessToken, "refresh_token", refreshToken)
        ));
    }

    // 로그인 실패 → 필터가 직접 401 + JSON 응답
    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request,
        HttpServletResponse response, AuthenticationException failed)
        throws IOException, ServletException {
        SecurityContextHolder.clearContext();
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);   // 로그인 실패도 401로 하는게 보통
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\": \"아이디 비번 틀림.\"}");
    }
}
```

> **왜 `super.unsuccessfulAuthentication(...)`을 부르지 않을까?**  
> 부모(`UsernamePasswordAuthenticationFilter`)의 기본 실패 처리는 `response.sendError(401)`을 호출한다.  
> `sendError`는 응답을 그 자리에서 끝내는 게 아니라 **`/error`로 ERROR 디스패치를 한 번 더** 돌리기 때문에,  
> 최종 응답이 무엇이 될지가 `/error` 처리와 인가 설정에 따라 달라진다(우회 경로).  
> 실패 메시지가 이미 정해져 있다면 **필터가 그 자리에서 응답을 끝내는 편**이 흐름이 짧고 예측 가능하다.  
> (응답 내용은 이전과 같은 401 + `{"error": "아이디 비번 틀림."}`이라 13장 실행결과 화면도 그대로다.)

---

## 10. 매 요청마다 토큰 검증 - JwtAccessTokenCheckAndSaveUserInfoFilter

![access token으로 인증된 요청](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img_1.png)

로그인 후 클라이언트가 access token을 가지고 인증이 필요한 곳에 접근할 때,  
**매 요청마다** access token을 검증하고 SecurityContext에 사용자 정보를 저장해야 한다.  
(`JwtLoginFilter`는 `/login`일 때만 동작하므로, 일반 요청에는 이 필터가 담당)

처리 흐름:
1. **토큰 없음** → 그냥 통과 (인증 필요한 곳이면 security가 `authenticationEntryPoint`로 보냄)
2. **refresh 토큰** → 그냥 통과 (`/api/refresh/reissue`는 permitAll이므로 무사 통과)
3. **access 토큰이 만료됐거나 위조됨** → `ERROR_CAUSE`에 이유를 남기고 통과 → `authenticationEntryPoint`로
4. **access 토큰 유효** → SecurityContext에 사용자 정보 저장 → 인증된 상태로 통과

```java
@RequiredArgsConstructor
public class JwtAccessTokenCheckAndSaveUserInfoFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
        FilterChain chain) throws ServletException, IOException {

        String token = getTokenFromRequest(request);

        if (token == null) {
            chain.doFilter(request, response);
            return;
        }

        // refresh 토큰이면 이 필터에서는 검증하지 않고 통과
        // getTokenType은 변조 토큰이면 null을 반환하므로, "refresh".equals(...)로 NPE를 방지한다.
        String tokenType = jwtUtil.getTokenType(token);
        if ("refresh".equals(tokenType)) {
            chain.doFilter(request, response);
            return;
        }

        // 만료된 토큰은 종류(access)를 읽을 수 있지만, 위조되거나 깨진 토큰은 읽을 수 없어 null이다
        if (!jwtUtil.validateToken(token)) {
            request.setAttribute("ERROR_CAUSE", tokenType == null ? "토큰무효" : "토큰만료");
            chain.doFilter(request, response);
            return;
        }

        // 유효한 access token → SecurityContext에 인증정보 저장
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

## 11. Refresh Token 재발급 - RefreshController

![access token 만료 확인 (재발급 직전 단계)](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img_2.png)

위 그림은 재발급 자체가 아니라 그 **직전 단계**로, 클라이언트가 만료된 access token으로 요청했다가 "만료됨" 응답을 받는 장면이다.  
이렇게 클라이언트가 access token 만료 응답을 받으면, refresh token으로 토큰 재발급을 요청한다.

![/api/refresh/reissue 흐름 1](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img_3.png)
![/api/refresh/reissue 흐름 2](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img_4.png)

`/api/refresh/reissue`는 `permitAll()`이므로 필터에서 refresh 토큰을 감지하면 그냥 통과시킨다.  
컨트롤러에서 refresh 토큰 검증을 수행한다.

### RefreshService

```java
@Service
@RequiredArgsConstructor
public class RefreshService {
    private final RefreshRepository refreshRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    // 토큰이 DB에 존재하는지 확인 (Controller에서 Entity 대신 boolean 사용)
    @Transactional(readOnly = true)
    public boolean existsByToken(String token) {
        return refreshRepository.findByToken(token) != null;
    }

    // Refresh Token 저장 (토큰에서 username 추출 → UserEntity 조회 → 저장)
    // 로그인 시점과 재발급 시점 모두 이 메서드 하나로 저장한다.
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

### RefreshController

```java
@RestController
@RequestMapping("/api/refresh")
@RequiredArgsConstructor
public class RefreshController {

    private final JwtUtil jwtUtil;
    private final RefreshService refreshService;

    @PostMapping("/reissue")
    public ResponseEntity<?> refreshAccessToken(@RequestHeader("Authorization") String refreshToken) {
        // refresh 토큰은 Authorization 헤더로 온다. 토큰 검사 필터와 똑같은 방식으로 잘라낸다.
        if (refreshToken == null || !refreshToken.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", "Refresh Token required"));
        }
        String token = refreshToken.substring(7);

        // 1. 폐기된 토큰(로그아웃)인지 검증 = DB에 있냐 없냐
        //    (탈취 등으로 이미 폐기된 토큰을 다시 쓰는 경우를 막는다)
        if (!refreshService.existsByToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", "Refresh Token discarded"));
        }

        // 2. 만료 검증 (삭제보다 먼저 검증한다) — 만료됐으면 DB에서도 정리하고 리턴
        if (!jwtUtil.validateToken(token)) {
            refreshService.deleteRefresh(token);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", "Refresh Token expired"));
        }

        // 3. 새 토큰을 만들고 기존 토큰과 교체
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

> **`replace("Bearer ", "")` 대신 `startsWith` + `substring(7)`**  
> `replace`는 문자열 **어디에 있든** 다 지우기 때문에, 토큰 값 안에 우연히 같은 글자가 있으면 토큰이 망가진다.  
> 또 헤더가 `Bearer` 없이 왔을 때도 조용히 통과해 버린다.  
> 토큰 검사 필터(`getTokenFromRequest`)와 **같은 방식**으로 접두어를 확인하고 잘라내는 편이 안전하고 읽기도 좋다.

---

## 12. 로그아웃 - LogoutController

![로그아웃 흐름](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img_5.png)

`/api/logout`은 `.authenticated()`이므로 access token을 가지고 요청해야 필터를 통과한다.  
Authorization 헤더에 Bearer방식으로 access token을 보내고,  
별도의 헤더(`RefreshToken`)로 refresh 토큰을 보내야 한다.

> ⚠️ 헤더 형식 주의: `Authorization` 헤더의 access token은 `Bearer xxx` 형태로 보내지만,  
> `RefreshToken` 헤더에는 **`Bearer ` 없이 순수 토큰 문자열만** 담아야 한다.  
> 아래 코드가 받은 값을 그대로 토큰으로 다루기 때문에(접두어 제거 안 함),  
> `Bearer `를 붙이면 토큰 검증부터 실패해 **401 `{"error": "Refresh Token invalid"}`** 가 돌아온다.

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
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("error", "Refresh Token invalid"));
        }
        if (!jwtUtil.extractUsername(refreshToken).equals(customUserAccount.getUsername())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                Map.of("error", "본인의 Refresh Token이 아닙니다."));
        }

        refreshService.deleteRefresh(refreshToken);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }
}
```

> **왜 토큰 주인을 확인할까?** 헤더로 받은 refresh 토큰을 그냥 지우면,  
> 로그인한 사람이 **다른 사람의 refresh 토큰 문자열을 넣어 남을 강제 로그아웃**시킬 수 있다.  
> 그래서 토큰이 유효한지 + 토큰의 username이 지금 인증된 사용자와 같은지 확인한 뒤 삭제한다.  
> (내 토큰으로 정상 로그아웃할 때의 응답은 그대로다.)

> ※ refresh 토큰을 삭제했기 때문에 refresh 토큰으로 재발급은 안된다.  
> 하지만 access token이 만료되기 전까지 기존 access token으로 로그인은 가능하다.  
> 여기서는 클라이언트가 기존 access token을 사용안한다고 믿는 거고,  
> 보안을 강화하려면 access token도 못 쓰게하는 별도의 기능이 서버에 필요하다.

---

## 13. 실행결과

### 로그인전 /api/my/info

```http
GET /api/my/info

HTTP/1.1 401
{"error": "인증이 필요합니다."}
```

### 회원가입전 로그인시도
![회원가입전 로그인시도](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img_7.png)

### 회원가입
![회원가입](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img_8.png)

### 회원가입 후 로그인시도 (access + refresh 토큰 발급)
![회원가입 후 로그인시도](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img_9.png)

### access token으로 /api/my/info 요청

```http
GET /api/my/info
Authorization: Bearer <accessToken>

HTTP/1.1 200
{"username":"user1","roles":["USER"]}
```

> 응답에 비밀번호는 (해시라도) 넣지 않는다. 화면에 필요 없는 값은 애초에 내려주지 않는 것이 원칙이다.

### access token 만료시 /api/my/info

```http
HTTP/1.1 401
{"error": "Access Token expired"}
```

위조되거나 깨진 토큰이면 `{"error": "Access Token invalid"}`가 온다.

### refresh 토큰 재발급 /api/refresh/reissue
![refresh 토큰 재발급](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img_12.png)

### 로그아웃 시도
(Authorization Bearer에 access token, 별도 헤더에 refresh 토큰)

![로그아웃 시도](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img_13.png)

### 로그아웃 후 재발급 신청 → discarded
![로그아웃 후 재발급 신청](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img_14.png)

### refresh 토큰 만료 → expired
![refresh 토큰 만료](spring_csr_jwt_access_refresh_images/refresh_token도있을때설명/img_15.png)

