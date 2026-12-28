package com.test.test.integration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.client.RestTemplate;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 앱 소셜 로그인 — 제공자가 발급한 진짜 토큰이라도 "우리 앱용"이 아니면 거부해야 한다.
 * 카카오/구글 서버는 MockRestServiceServer로 흉내 낸다.
 */
@TestPropertySource(properties = {
        "app.oauth2.google-client-ids=our-web-client,our-android-client",
        "app.oauth2.kakao-app-id=1234"
})
class AppOAuth2AudienceIntegrationTest extends ApiIntegrationTestSupport {

    @Autowired
    RestTemplate restTemplate;

    private MockRestServiceServer provider;

    @BeforeEach
    void setUp() {
        provider = MockRestServiceServer.bindTo(restTemplate).ignoreExpectOrder(true).build();
    }

    @AfterEach
    void tearDown() {
        restTemplate.setRequestFactory(new org.springframework.http.client.SimpleClientHttpRequestFactory());
    }

    @Test
    @DisplayName("다른 앱이 받은 구글 토큰으로는 로그인할 수 없다 → 401")
    void google_token_issued_for_other_app_is_rejected() throws Exception {
        google("someone-elses-client");
        oauthLogin("google").andExpect(status().isUnauthorized()).andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("우리 앱용 구글 토큰이면 로그인된다")
    void google_token_issued_for_our_app_is_accepted() throws Exception {
        google("our-android-client");
        oauthLogin("google").andExpect(status().isOk()).andExpect(jsonPath("$.data.access_token").isNotEmpty());
    }

    @Test
    @DisplayName("다른 앱이 받은 카카오 토큰으로는 로그인할 수 없다 → 401")
    void kakao_token_issued_for_other_app_is_rejected() throws Exception {
        kakao(9999);
        oauthLogin("kakao").andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("우리 앱용 카카오 토큰이면 로그인된다")
    void kakao_token_issued_for_our_app_is_accepted() throws Exception {
        kakao(1234);
        oauthLogin("kakao").andExpect(status().isOk()).andExpect(jsonPath("$.data.access_token").isNotEmpty());
    }

    private void google(String audience) {
        provider.expect(ExpectedCount.manyTimes(), requestTo(startsWith("https://oauth2.googleapis.com/tokeninfo")))
                .andRespond(withSuccess("{\"aud\":\"" + audience + "\",\"sub\":\"555\"}", MediaType.APPLICATION_JSON));
        provider.expect(ExpectedCount.manyTimes(), requestTo("https://www.googleapis.com/oauth2/v3/userinfo"))
                .andRespond(withSuccess("{\"sub\":\"555\",\"email\":\"g@example.com\",\"name\":\"구글\"}", MediaType.APPLICATION_JSON));
    }

    private void kakao(int appId) {
        provider.expect(ExpectedCount.manyTimes(), requestTo("https://kapi.kakao.com/v1/user/access_token_info"))
                .andRespond(withSuccess("{\"id\":777,\"app_id\":" + appId + "}", MediaType.APPLICATION_JSON));
        provider.expect(ExpectedCount.manyTimes(), requestTo("https://kapi.kakao.com/v2/user/me"))
                .andRespond(withSuccess("{\"id\":777,\"kakao_account\":{\"email\":\"k@example.com\",\"profile\":{\"nickname\":\"카카오\"}}}", MediaType.APPLICATION_JSON));
    }

    private ResultActions oauthLogin(String providerName) throws Exception {
        return mockMvc.perform(post("/api/oauth2/providers/{p}/tokens", providerName)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"accessToken\":\"provider-token\"}"));
    }
}
