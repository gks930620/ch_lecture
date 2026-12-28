package com.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import jakarta.servlet.http.Cookie;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.util.UriComponentsBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 소셜 로그인 CSRF 방지 테스트.
 *
 * 공격자는 자기 계정으로 카카오 로그인을 하다가, 마지막 단계의 주소(code와 state가 담긴 redirect-uri)를
 * 열지 않고 복사해 피해자에게 보낼 수 있다. 피해자가 그 주소를 열면 "공격자 계정"으로 로그인된다.
 * 그래서 로그인을 시작한 브라우저와 돌아온 브라우저가 같은지 확인해야 한다.
 */
@SpringBootTest(properties = {
        "jwt.secret=test-secret-key-only-for-junit-0123456789",
        "KAKAO_CLIENT_ID=test", "GOOGLE_CLIENT_ID=test", "GOOGLE_CLIENT_SECRET=test"
})
@AutoConfigureMockMvc
class OAuth2StateIntegrationTest {

    // 카카오의 토큰 발급·사용자 정보 API를 흉내 내는 서버
    private static final HttpServer FAKE_KAKAO = startFakeKakao();

    @Autowired
    MockMvc mockMvc;

    @DynamicPropertySource
    static void useFakeKakao(DynamicPropertyRegistry registry) {
        String base = "http://localhost:" + FAKE_KAKAO.getAddress().getPort();
        registry.add("spring.security.oauth2.client.provider.kakao.token-uri", () -> base + "/token");
        registry.add("spring.security.oauth2.client.provider.kakao.user-info-uri", () -> base + "/me");
    }

    @AfterAll
    static void stopFakeKakao() {
        FAKE_KAKAO.stop(0);
    }

    @Test
    @DisplayName("로그인을 시작한 브라우저로 돌아오면 로그인된다")
    void same_browser_can_login() throws Exception {
        Attempt attempt = startLogin();
        callback(attempt.state(), attempt.cookie())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isNotEmpty());
    }

    @Test
    @DisplayName("다른 브라우저(쿠키 없음)에서 연 콜백 주소로는 로그인되지 않는다 → 401")
    void callback_in_other_browser_is_rejected() throws Exception {
        Attempt attacker = startLogin();
        callback(attacker.state(), null).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("피해자도 로그인을 시작한 상태여도, 공격자의 state로는 로그인되지 않는다 → 401")
    void callback_with_state_of_other_attempt_is_rejected() throws Exception {
        Attempt attacker = startLogin();
        Attempt victim = startLogin();
        callback(attacker.state(), victim.cookie()).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("한 번 사용한 콜백 주소는 다시 쓸 수 없다 → 401")
    void callback_cannot_be_replayed() throws Exception {
        Attempt attempt = startLogin();
        callback(attempt.state(), attempt.cookie());
        callback(attempt.state(), attempt.cookie()).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("state 쿠키는 자바스크립트로 읽을 수 없고, 다른 사이트의 POST 요청에는 붙지 않는다")
    void state_cookie_is_protected() throws Exception {
        String header = mockMvc.perform(get("/custom-oauth2/login/kakao")).andReturn().getResponse().getHeader("Set-Cookie");
        assertThat(header).isNotNull().contains("HttpOnly").contains("SameSite=Lax");
    }

    private record Attempt(String state, Cookie cookie) {
    }

    /** 로그인 버튼을 눌렀을 때: 카카오 주소에 담긴 state와, 이 브라우저에 저장된 쿠키 */
    private Attempt startLogin() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(get("/custom-oauth2/login/kakao")).andReturn().getResponse();
        String authorizationUrl = new ObjectMapper().readTree(response.getContentAsString()).path("authorizationUrl").asText();
        String state = UriComponentsBuilder.fromUriString(authorizationUrl).build().getQueryParams().getFirst("state");
        return new Attempt(state, response.getCookie("oauth2_state"));
    }

    /** 카카오 로그인을 마치고 돌아온 요청 */
    private ResultActions callback(String state, Cookie cookie) throws Exception {
        var request = get("/login/oauth2/code/kakao").param("code", "test-code").param("state", state);
        if (cookie != null) {
            request.cookie(cookie);
        }
        return mockMvc.perform(request);
    }

    private static HttpServer startFakeKakao() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            respond(server, "/token", """
                    {"token_type":"bearer","access_token":"kakao-token","expires_in":3600}""");
            respond(server, "/me", """
                    {"id":4663000000777,"kakao_account":{"email":"s@example.com","profile":{"nickname":"상태확인"}}}""");
            server.start();
            return server;
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private static void respond(HttpServer server, String path, String json) {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        server.createContext(path, exchange -> {
            exchange.getRequestBody().readAllBytes();
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
    }
}
