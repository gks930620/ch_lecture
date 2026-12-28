package com.test.test.integration;

import com.test.test.community.CommunityEntity;
import com.test.test.community.repository.CommunityRepository;
import com.test.test.file.repository.FileRepository;
import com.test.test.jwt.repository.RefreshRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 잘못된 요청과 경계 상황에서 알맞은 상태 코드로 응답하는지 확인 */
class ErrorHandlingIntegrationTest extends ApiIntegrationTestSupport {

    @Autowired CommunityRepository communityRepository;
    @Autowired FileRepository fileRepository;
    @Autowired RefreshRepository refreshRepository;
    @Autowired EntityManager entityManager;

    @Test
    @DisplayName("searchType 없이 keyword만 보내도 500이 나지 않는다")
    void keyword_without_search_type_is_ok() throws Exception {
        mockMvc.perform(get("/api/communities").param("keyword", "인형")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("없는 주소는 404, 허용하지 않는 메서드는 405")
    void unknown_url_is_404_and_wrong_method_is_405() throws Exception {
        mockMvc.perform(get("/no-such-page")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"));
        mockMvc.perform(put("/api/users")).andExpect(status().isMethodNotAllowed());
    }

    @Test
    @DisplayName("파일 조회의 refType이 잘못되면 다른 API와 같은 형식의 400")
    void invalid_ref_type_uses_common_error_format() throws Exception {
        mockMvc.perform(get("/api/files").param("refId", "1").param("refType", "WRONG"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("TYPE_MISMATCH"));
    }

    @Test
    @DisplayName("로그인 본문이 JSON이 아니면 500이 아니라 400")
    void malformed_login_json_is_bad_request() throws Exception {
        mockMvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_JSON"));
    }

    @Test
    @DisplayName("위조된 토큰은 INVALID_TOKEN으로 응답한다 (재발급을 시도할 필요가 없음을 알림)")
    void tampered_token_is_invalid_token() throws Exception {
        String access = loginDefaultUser().accessToken();
        mockMvc.perform(get("/api/users/me")
                        .header(HttpHeaders.AUTHORIZATION, bearer(access.substring(0, access.length() - 5) + "abcde")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("INVALID_TOKEN"));
    }

    @Test
    @DisplayName("앱은 RefreshToken 헤더로 보낸 토큰이 서버에서 폐기된다")
    void app_logout_discards_refresh_token() throws Exception {
        Tokens tokens = loginDefaultUser();
        mockMvc.perform(post("/api/logout")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokens.accessToken()))
                        .header("RefreshToken", tokens.refreshToken()))
                .andExpect(status().isOk());

        assertThat(refreshRepository.findByToken(tokens.refreshToken())).isNull();
    }

    @Test
    @DisplayName("글을 조회하면 조회수만 오르고 수정일시는 그대로다")
    void viewing_increases_only_view_count() throws Exception {
        CommunityEntity before = community(1L);
        LocalDateTime updatedAt = before.getUpdatedAt();
        int viewCount = before.getViewCount();

        mockMvc.perform(get("/api/communities/1")).andExpect(status().isOk());

        assertThat(community(1L).getViewCount()).isEqualTo(viewCount + 1);
        assertThat(community(1L).getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    @DisplayName("본문에 넣은 에디터 이미지는 글에 연결되고, 본문에서 빼면 연결이 풀린다")
    void editor_images_are_linked_to_community() throws Exception {
        Tokens tokens = loginDefaultUser();
        String body = mockMvc.perform(multipart("/api/files")
                        .file(new MockMultipartFile("files", "a.png", "image/png", "x".getBytes()))
                        .param("refId", "0").param("refType", "COMMUNITY").param("usage", "IMAGES")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokens.accessToken())))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String url = objectMapper.readTree(body).path("data").get(0).asText();

        String created = mockMvc.perform(post("/api/communities")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokens.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON).content(json("<p><img src='" + url + "'></p>")))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long id = objectMapper.readTree(created).path("data").asLong();
        assertThat(refIdOf(url)).isEqualTo(id);

        mockMvc.perform(put("/api/communities/" + id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokens.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON).content(json("<p>이미지를 뺐습니다</p>")))
                .andExpect(status().isOk());
        assertThat(refIdOf(url)).isZero();
    }

    @Test
    @DisplayName("삭제한 댓글은 수정할 수 없고, 남의 댓글 삭제는 '삭제' 문구로 거부된다")
    void comment_rules() throws Exception {
        String user5 = login("user5").accessToken();
        String created = mockMvc.perform(post("/api/communities/1/comments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(user5))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"댓글\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(created).path("data").path("id").asLong();

        mockMvc.perform(delete("/api/comments/" + id).header(HttpHeaders.AUTHORIZATION, bearer(login("user6").accessToken())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You can only delete your own Comment"));
        mockMvc.perform(delete("/api/comments/" + id).header(HttpHeaders.AUTHORIZATION, bearer(user5)))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/comments/" + id).header(HttpHeaders.AUTHORIZATION, bearer(user5))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"부활\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("같은 이름의 채팅방은 409")
    void duplicate_room_name_is_conflict() throws Exception {
        String access = loginDefaultUser().accessToken();
        for (int expected : new int[]{201, 409}) {
            mockMvc.perform(post("/api/rooms").header(HttpHeaders.AUTHORIZATION, bearer(access))
                            .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"중복방\"}"))
                    .andExpect(status().is(expected));
        }
    }

    @Test
    @DisplayName("Actuator는 health만 공개하고 나머지는 로그인이 필요하다")
    void actuator_is_protected() throws Exception {
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mockMvc.perform(get("/actuator/metrics")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/actuator/loggers/com.test.test")
                        .header(HttpHeaders.AUTHORIZATION, bearer(loginDefaultUser().accessToken()))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"configuredLevel\":\"DEBUG\"}"))
                .andExpect(status().isForbidden());
    }

    private String json(String content) throws Exception {
        return objectMapper.writeValueAsString(java.util.Map.of("title", "제목", "content", content));
    }

    private Long refIdOf(String url) {
        entityManager.flush();
        entityManager.clear();
        return fileRepository.findAll().stream().filter(f -> url.equals(f.getFilePath())).findFirst().orElseThrow().getRefId();
    }

    private CommunityEntity community(Long id) {
        entityManager.flush();
        entityManager.clear();
        return communityRepository.findById(id).orElseThrow();
    }
}
