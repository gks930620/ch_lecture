package com.test.test.jwt.service;

import com.test.test.jwt.model.OAuthProvider;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * 앱이 보낸 카카오/구글 access token이 "우리 앱에 발급된 것"인지 확인한다.
 *
 * <p>왜 필요한가: 토큰이 진짜라는 것과, 우리 앱에 로그인하려고 발급됐다는 것은 다르다.
 * 사용자가 다른 앱(악의적인 앱)에 구글 로그인을 하면 그 앱은 사용자의 진짜 토큰을 갖게 된다.
 * 그 토큰을 우리 서버에 보내면 사용자 정보 조회는 성공하므로, 발급 대상을 확인하지 않으면
 * 다른 앱 운영자가 사용자의 우리 서비스 계정으로 로그인할 수 있다.
 *
 * <p>설정이 비어 있으면 확인할 기준이 없으므로 통과시키지 않고 거부한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AppTokenAudienceVerifier {

    private static final String GOOGLE_TOKENINFO_URL =
            "https://oauth2.googleapis.com/tokeninfo?access_token={token}";
    private static final String KAKAO_TOKENINFO_URL = "https://kapi.kakao.com/v1/user/access_token_info";

    private final RestTemplate restTemplate;

    // 구글은 웹/안드로이드/iOS 클라이언트 ID가 각각 다르므로 여러 개를 허용한다 (쉼표로 구분)
    @Value("${app.oauth2.google-client-ids:}")
    private List<String> googleClientIds;

    // 카카오 개발자 콘솔의 "앱 ID" (REST API 키가 아니라 숫자로 된 ID)
    @Value("${app.oauth2.kakao-app-id:}")
    private String kakaoAppId;

    /** 우리 앱에 발급된 토큰이면 true. 토큰 자체가 유효하지 않으면 RestClientException이 발생한다. */
    public boolean isIssuedForOurApp(OAuthProvider provider, String accessToken) {
        return switch (provider) {
            case GOOGLE -> {
                Object audience = get(GOOGLE_TOKENINFO_URL, new HttpHeaders(), accessToken).get("aud");
                yield audience != null && googleClientIds.contains(String.valueOf(audience));
            }
            case KAKAO -> {
                if (kakaoAppId.isBlank()) {
                    log.error("KAKAO_APP_ID가 설정되지 않아 앱 카카오 로그인을 거부합니다.");
                    yield false;
                }
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(accessToken);
                yield kakaoAppId.equals(String.valueOf(get(KAKAO_TOKENINFO_URL, headers).get("app_id")));
            }
        };
    }

    private Map<String, Object> get(String url, HttpHeaders headers, Object... uriVariables) {
        Map<String, Object> body = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers),
                new ParameterizedTypeReference<Map<String, Object>>() {
                }, uriVariables).getBody();
        return body != null ? body : Map.of();
    }
}
