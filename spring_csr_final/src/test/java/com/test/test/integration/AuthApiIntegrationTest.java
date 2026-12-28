package com.test.test.integration;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthApiIntegrationTest extends ApiIntegrationTestSupport {

    @Test
    void repeated_login_in_same_second_succeeds() throws Exception {
        // 더블클릭·두 기기 동시 로그인: 같은 초에 발급돼도 refresh 토큰은 매번 달라야 한다
        java.util.Set<String> refreshTokens = new java.util.HashSet<>();
        for (int i = 0; i < 5; i++) {
            refreshTokens.add(loginDefaultUser().refreshToken());
        }
        org.assertj.core.api.Assertions.assertThat(refreshTokens).hasSize(5);
    }

    @Test
    void login_api_returns_access_and_refresh_tokens() throws Exception {
        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "gks930620",
                                  "password": "1234"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.refresh_token").isNotEmpty());
    }

    @Test
    void users_api_creates_user() throws Exception {
        String username = "it_user_" + UUID.randomUUID().toString().substring(0, 8);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "1234",
                                  "email": "%s@example.com",
                                  "nickname": "tester"
                                }
                                """.formatted(username, username)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void users_me_api_returns_current_user() throws Exception {
        Tokens tokens = loginDefaultUser();

        mockMvc.perform(get("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokens.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value("gks930620"));
    }

    @Test
    void tokens_refresh_api_reissues_tokens() throws Exception {
        Tokens tokens = loginDefaultUser();

        mockMvc.perform(post("/api/tokens/refresh")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.refreshToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.access_token").isNotEmpty())
                .andExpect(jsonPath("$.data.refresh_token").isNotEmpty());
    }

    @Test
    void logout_api_returns_success_message() throws Exception {
        Tokens tokens = loginDefaultUser();

        mockMvc.perform(post("/api/logout")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokens.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logged out successfully"));
    }

    /**
     * 앱 OAuth2 로그인은 "제공자가 발급한 access token"이 있어야만 우리 JWT를 발급한다.
     * body 에 id 만 적어 보내는 예전 방식 요청은 거부돼야 한다 — 남의 계정 사칭을 막는 지점.
     * (성공 케이스는 실제 카카오/구글 토큰이 필요해서 통합테스트로 자동화하지 않는다)
     */
    @Test
    void oauth2_provider_tokens_api_rejects_request_without_provider_access_token() throws Exception {
        mockMvc.perform(post("/api/oauth2/providers/google/tokens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": "it-social-1234",
                                  "email": "it-social@example.com",
                                  "displayName": "Integration Social"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
}
