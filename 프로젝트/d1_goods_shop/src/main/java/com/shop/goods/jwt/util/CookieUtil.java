package com.shop.goods.jwt.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import org.springframework.http.ResponseCookie;

/**
 * 토큰 쿠키 관련 도우미. (spring_csr_final 강의의 웹 방식과 동일)
 *
 * 토큰을 httpOnly 쿠키에 두는 이유:
 *  - JS로 못 읽으므로 XSS로 토큰이 그대로 탈취되는 것을 막는다 (localStorage는 JS로 읽힘)
 *  - 대신 CSRF 위험이 생기므로 SameSite=Lax로 완화한다
 *  → "localStorage에 둘지 쿠키에 둘지"는 각각 위험이 다르다. 이 강의는 쿠키 방식을 쓴다.
 */
public class CookieUtil {

    // 토큰 쿠키 추가 (maxAge를 안 주는 세션 쿠키 → 브라우저를 닫으면 사라진다.
    //  브라우저가 켜져 있는 동안의 만료는 JWT 자체의 만료 시간으로 검증된다)
    public static void addTokenCookie(HttpServletResponse response, String name, String value,
        boolean secure) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
            .httpOnly(true)
            .secure(secure)   // 로컬(HTTP): false, 운영(HTTPS): true
            .sameSite("Lax")
            .path("/")
            .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    // 쿠키 삭제 (maxAge=0)
    public static void expireCookie(HttpServletResponse response, String name) {
        ResponseCookie cookie = ResponseCookie.from(name, "")
            .httpOnly(true)
            .sameSite("Lax")
            .path("/")
            .maxAge(0)
            .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    // 요청 쿠키에서 값 꺼내기
    public static String getCookieValue(HttpServletRequest request, String name) {
        if (request.getCookies() == null) {
            return null;
        }
        return Arrays.stream(request.getCookies())
            .filter(cookie -> name.equals(cookie.getName()))
            .map(Cookie::getValue)
            .findFirst()
            .orElse(null);
    }
}
