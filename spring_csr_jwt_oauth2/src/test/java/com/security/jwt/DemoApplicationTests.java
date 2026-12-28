package com.security.jwt;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// .env 없이도 테스트가 돌도록 필요한 값을 직접 넣는다
@SpringBootTest(properties = {
        "jwt.secret=test-secret-key-only-for-junit-0123456789",
        "KAKAO_CLIENT_ID=test", "GOOGLE_CLIENT_ID=test", "GOOGLE_CLIENT_SECRET=test"
})
@AutoConfigureMockMvc
class DemoApplicationTests {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("서버가 기동되고(Bean 순환참조 없음) 카카오 로그인 주소를 돌려준다")
    void application_starts_and_returns_authorization_url() throws Exception {
        mockMvc.perform(get("/custom-oauth2/login/kakao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorizationUrl").exists());
    }
}
