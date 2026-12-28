package com.test.test.jwt.controller;

import com.test.test.common.dto.ApiResponse;
import com.test.test.jwt.JwtUtil;
import com.test.test.jwt.entity.UserEntity;
import com.test.test.jwt.model.OAuthProvider;
import com.test.test.jwt.model.UserDTO;
import com.test.test.jwt.repository.UserRepository;
import com.test.test.jwt.service.AppTokenAudienceVerifier;
import com.test.test.jwt.service.RefreshService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * 앱(네이티브 SDK) OAuth2 로그인 → 우리 서버 JWT 발급.
 *
 * <p>앱은 카카오/구글 SDK로 로그인한 뒤 <b>제공자가 발급한 access token</b>만 보낸다.
 * 서버는 그 토큰으로 카카오/구글에 "이 토큰 주인이 누구냐"고 직접 물어보고,
 * 그 응답에 들어 있는 id 로만 우리 JWT를 만든다.
 * 이때 토큰이 <b>우리 앱에 발급된 것인지</b>도 함께 확인한다 ({@link AppTokenAudienceVerifier}).
 */
@Slf4j
@RestController
@RequestMapping("/api/oauth2/providers")
@RequiredArgsConstructor
public class AppOAuth2Controller {

    // 제공자에게 "이 access token 주인이 누구냐"고 물어보는 주소
    private static final String KAKAO_USERINFO_URL = "https://kapi.kakao.com/v2/user/me";
    private static final String GOOGLE_USERINFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo";

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final RefreshService refreshService;

    private final RestTemplate restTemplate;
    private final AppTokenAudienceVerifier audienceVerifier;

    @PostMapping("/{provider}/tokens")
    public ResponseEntity<ApiResponse<Map<String, String>>> oauthAppLogin(
            @PathVariable("provider") String provider,
            @RequestBody Map<String, String> request) {

        // ⚠️ 예전에는 body 로 들어온 id(카카오/구글 회원번호)를 그대로 믿고 토큰을 발급했다. 그러면 안 된다.
        //    이 URL은 "로그인 전"이라 SecurityConfig에서 permitAll이고, body는 클라이언트가 아무 값이나
        //    적어 보낼 수 있는 값이다. 즉 남의 카카오 회원번호만 알면 그 사람 JWT를 그냥 받아갈 수 있었다(인증 우회).
        //    "누구인지"를 증명할 수 있는 건 제공자가 발급한 access token 뿐이므로,
        //    서버가 그 토큰으로 제공자에게 직접 확인한 결과만 신뢰한다.
        String providerAccessToken = request.get("accessToken");
        if (providerAccessToken == null) {
            providerAccessToken = request.get("access_token"); // 스네이크 케이스로 보내는 SDK도 있어서 같이 허용
        }
        if (providerAccessToken == null || providerAccessToken.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.fail("accessToken is required"));
        }

        OAuthProvider oAuthProvider;
        try {
            oAuthProvider = OAuthProvider.from(provider);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.fail("Unknown provider: " + provider));
        }

        // 1) 우리 앱에 발급된 토큰인지 확인한 뒤, 그 토큰으로 제공자에게 신원 확인
        Map<String, Object> attributes;
        try {
            if (!audienceVerifier.isIssuedForOurApp(oAuthProvider, providerAccessToken)) {
                log.warn("{} 로그인 거부: 우리 앱에 발급된 토큰이 아님", provider);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.fail("Invalid " + provider + " access token"));
            }
            attributes = fetchUserInfo(oAuthProvider, providerAccessToken);
        } catch (RestClientException e) {
            // 토큰이 가짜거나 만료됐으면 제공자가 401을 준다 → 우리도 로그인 실패 처리
            log.warn("{} access token 검증 실패: {}", provider, e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.fail("Invalid " + provider + " access token"));
        }

        // 2) 확인된 정보로 사용자 생성/갱신 — 웹 OAuth2(CustomOAuth2UserService)와 같은 파싱 코드를 재사용
        UserDTO oauthUser = oAuthProvider.toUserEntity(attributes, passwordEncoder);

        UserEntity user = userRepository.findByUsername(oauthUser.getUsername()).orElse(null);
        if (user == null) {
            user = userRepository.save(oauthUser.toEntity());
        } else if (!oAuthProvider.getRegistrationId().equals(user.getProvider())) {
            // 같은 아이디의 일반 계정이 먼저 만들어져 있으면 연결하지 않는다 (웹 로그인과 같은 규칙)
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.fail("Account conflict"));
        } else {
            user.setEmail(oauthUser.getEmail());
            user.setNickname(oauthUser.getNickname());
            userRepository.save(user);
        }

        // 3) 우리 서비스의 JWT 발급
        String accessToken = jwtUtil.createAccessToken(user.getUsername());
        String refreshToken = jwtUtil.createRefreshToken(user.getUsername());
        refreshService.saveRefresh(refreshToken);

        Map<String, String> tokenData = Map.of(
                "access_token", accessToken,
                "refresh_token", refreshToken
        );

        return ResponseEntity.ok(ApiResponse.success("OAuth login success", tokenData));
    }

    /**
     * access token 을 Authorization 헤더에 담아 제공자에게 사용자 정보를 요청한다.
     * 토큰이 유효하지 않으면 제공자가 4xx를 내려주고 RestTemplate이 예외를 던진다.
     */
    private Map<String, Object> fetchUserInfo(OAuthProvider provider, String accessToken) {
        String url = (provider == OAuthProvider.KAKAO) ? KAKAO_USERINFO_URL : GOOGLE_USERINFO_URL;

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                new ParameterizedTypeReference<Map<String, Object>>() {
                }
        );

        if (response.getBody() == null) {
            throw new RestClientException("user info response is empty");
        }

        Map<String, Object> attributes = new HashMap<>(response.getBody());

        // 카카오 회원번호는 자릿수가 커서 JSON 파싱 결과가 Integer 일 수도 Long 일 수도 있다.
        // OAuthProvider.KAKAO 가 (Long)으로 캐스팅하므로 여기서 Long 으로 맞춰준다.
        if (provider == OAuthProvider.KAKAO && attributes.get("id") instanceof Number id) {
            attributes.put("id", id.longValue());
        }
        return attributes;
    }
}
