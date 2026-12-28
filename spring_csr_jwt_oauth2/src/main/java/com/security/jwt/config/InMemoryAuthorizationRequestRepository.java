package com.security.jwt.config;

import jakarta.servlet.http.Cookie;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.stereotype.Component;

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
