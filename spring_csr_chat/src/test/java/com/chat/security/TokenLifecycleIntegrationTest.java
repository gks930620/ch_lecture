package com.chat.security;

import com.chat.security.entity.UserEntity;
import com.chat.security.repository.RefreshRepository;
import com.chat.security.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 토큰의 재발급·폐기·오류 상황 테스트 */
@SpringBootTest(properties = {
        "jwt.secret=test-secret-key-only-for-junit-0123456789"
})
@AutoConfigureMockMvc
class TokenLifecycleIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired RefreshRepository refreshRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtUtil jwtUtil;

    private String username;

    @BeforeEach
    void createUser() {
        username = newUser();
    }

    @Test
    @DisplayName("같은 refresh 토큰으로 동시에 재발급을 요청해도 한 번만 성공한다")
    void refresh_token_can_be_used_only_once() throws Exception {
        for (int round = 0; round < 5; round++) {
            String refresh = login(username).path("refresh_token").asText();
            int threads = 8;
            ExecutorService pool = Executors.newFixedThreadPool(threads);
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Integer>> results = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    return mockMvc.perform(post("/api/refresh/reissue").header("Authorization", "Bearer " + refresh))
                            .andReturn().getResponse().getStatus();
                }));
            }
            start.countDown();
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> result : results) {
                statuses.add(result.get());
            }
            pool.shutdown();
            assertThat(statuses).filteredOn(s -> s == 200).hasSize(1);
            assertThat(statuses).filteredOn(s -> s != 200).containsOnly(401);
        }
    }

    @Test
    @DisplayName("로그아웃에 access 토큰을 잘못 넣으면 성공으로 응답하지 않는다")
    void logout_with_access_token_is_rejected() throws Exception {
        String access = login(username).path("access_token").asText();
        mockMvc.perform(post("/api/logout").header("Authorization", "Bearer " + access).header("RefreshToken", access))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("남의 refresh 토큰은 폐기할 수 없다 → 403")
    void logout_with_others_refresh_token_is_forbidden() throws Exception {
        String victimRefresh = login(newUser()).path("refresh_token").asText();
        String access = login(username).path("access_token").asText();

        mockMvc.perform(post("/api/logout").header("Authorization", "Bearer " + access).header("RefreshToken", victimRefresh))
                .andExpect(status().isForbidden());
        assertThat(refreshRepository.findByToken(victimRefresh)).isNotNull();
    }

    @Test
    @DisplayName("토큰은 유효하지만 사용자가 DB에 없으면 500이 아니라 401")
    void token_of_missing_user_is_unauthorized() throws Exception {
        mockMvc.perform(get("/api/me").header("Authorization", "Bearer " + jwtUtil.createAccessToken("no-such-user")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("위조된 토큰은 '만료'가 아니라 '유효하지 않음'으로 응답한다")
    void tampered_token_is_reported_as_invalid() throws Exception {
        String access = login(username).path("access_token").asText();
        mockMvc.perform(get("/api/me").header("Authorization", "Bearer " + access.substring(0, access.length() - 5) + "abcde"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Access Token invalid"));
    }

    @Test
    @DisplayName("없는 방을 조회하면 401이 아니라 404")
    void missing_room_is_not_found() throws Exception {
        String access = login(username).path("access_token").asText();
        mockMvc.perform(get("/api/room/999999").header("Authorization", "Bearer " + access))
                .andExpect(status().isNotFound());
    }

    private String newUser() {
        UserEntity user = new UserEntity();
        user.setUsername("t-" + UUID.randomUUID().toString().substring(0, 12));
        user.setPassword(passwordEncoder.encode("1234"));
        user.setRoles(List.of("USER"));
        return userRepository.save(user).getUsername();
    }

    private JsonNode login(String name) throws Exception {
        String body = mockMvc.perform(post("/login").contentType("application/json")
                        .content("{\"username\":\"" + name + "\",\"password\":\"1234\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return new ObjectMapper().readTree(body);
    }
}
