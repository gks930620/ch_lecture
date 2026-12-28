package com.test.test.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 파일 API의 "인가" 테스트 — 로그인했더라도 남의 글/파일은 건드릴 수 없어야 한다.
 */
class FileApiSecurityIntegrationTest extends ApiIntegrationTestSupport {

    @Test
    @DisplayName("남의 글에는 파일을 붙일 수 없다 → 403")
    void upload_to_others_community_is_forbidden() throws Exception {
        Long communityId = createCommunity(login("user4"));

        upload(login("user5"), communityId, "ATTACHMENT", "a.txt")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("ACCESS_DENIED"));
    }

    @Test
    @DisplayName("없는 글에는 파일을 붙일 수 없다 → 404")
    void upload_to_missing_community_is_not_found() throws Exception {
        upload(login("user4"), 999_999L, "ATTACHMENT", "a.txt").andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("남의 첨부파일은 삭제할 수 없고(403), 본인은 삭제할 수 있다(200)")
    void delete_others_file_is_forbidden() throws Exception {
        Tokens owner = login("user4");
        Long communityId = createCommunity(owner);
        upload(owner, communityId, "ATTACHMENT", "a.txt").andExpect(status().isCreated());
        Long fileId = firstFileId(communityId, "ATTACHMENT");

        mockMvc.perform(delete("/api/files/{id}", fileId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(login("user5").accessToken())))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/files/{id}", fileId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(owner.accessToken())))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("에디터 이미지는 글 등록 전이므로 refId=0 으로 올릴 수 있다")
    void editor_image_can_be_uploaded_before_community_exists() throws Exception {
        upload(login("user4"), 0L, "IMAGES", "a.PNG").andExpect(status().isCreated());
    }

    @ParameterizedTest
    @ValueSource(strings = {"evil.html", "evil.svg", "evil.HTM", "evil.js", "noextension", "evil.png.html"})
    @DisplayName("브라우저에서 실행될 수 있는 형식은 업로드할 수 없다 → 400")
    void dangerous_extension_is_rejected(String filename) throws Exception {
        Tokens tokens = login("user4");
        upload(tokens, createCommunity(tokens), "ATTACHMENT", filename)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("본문 이미지 용도로는 이미지 확장자만 허용한다 → 400")
    void images_usage_accepts_only_image() throws Exception {
        upload(login("user4"), 0L, "IMAGES", "a.pdf").andExpect(status().isBadRequest());
    }

    private ResultActions upload(Tokens tokens, Long refId, String usage, String filename) throws Exception {
        return mockMvc.perform(multipart("/api/files")
                .file(new MockMultipartFile("files", filename, "image/png", "x".getBytes()))
                .param("refId", String.valueOf(refId))
                .param("refType", "COMMUNITY")
                .param("usage", usage)
                .header(HttpHeaders.AUTHORIZATION, bearer(tokens.accessToken())));
    }

    private Long firstFileId(Long refId, String usage) throws Exception {
        String body = mockMvc.perform(get("/api/files")
                        .param("refId", String.valueOf(refId))
                        .param("refType", "COMMUNITY")
                        .param("usage", usage))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode data = objectMapper.readTree(body).path("data");
        return data.get(0).path("fileId").asLong();
    }
}
