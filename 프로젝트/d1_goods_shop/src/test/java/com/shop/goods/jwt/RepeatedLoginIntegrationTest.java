package com.shop.goods.jwt;

import com.shop.goods.jwt.entity.UserEntity;
import com.shop.goods.jwt.repository.UserRepository;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 로그인 버튼 더블클릭, 두 기기 동시 로그인처럼 같은 초에 여러 번 로그인하는 상황 */
@SpringBootTest(properties = {
        // 64자 이상이면 HS512로 서명되어 토큰이 가장 길어진다 → DB 컬럼 길이까지 함께 확인
        "jwt.secret=test-secret-key-only-for-junit-0123456789-0123456789-0123456789-0123456789",
        "spring.datasource.url=jdbc:h2:mem:login-test"  // 실제 ./data 파일을 건드리지 않는다
})
@AutoConfigureMockMvc
@Transactional
class RepeatedLoginIntegrationTest {

    // 소셜 로그인 아이디(google + 21자리) 길이의 긴 아이디
    private static final String USERNAME = "google100000000000000000009";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("같은 초에 여러 번 로그인해도 모두 성공하고, refresh 토큰은 매번 다르다")
    void repeated_login_in_same_second_succeeds() throws Exception {
        UserEntity user = new UserEntity();
        user.setUsername(USERNAME);
        user.setPassword(passwordEncoder.encode("1234"));
        user.setRoles("ROLE_USER");
        userRepository.save(user);

        Set<String> refreshTokens = new HashSet<>();
        for (int i = 0; i < 5; i++) {
            // 이 프로젝트는 토큰을 응답 본문이 아니라 HttpOnly 쿠키로 내려준다
            String refreshToken = mockMvc.perform(post("/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"" + USERNAME + "\",\"password\":\"1234\"}"))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getCookie("refresh_token").getValue();
            refreshTokens.add(refreshToken);
        }

        assertThat(refreshTokens).hasSize(5).doesNotContain("");
    }
}
