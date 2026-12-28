package com.ch.basic.file;

import com.ch.basic.file.entity.FileEntity;
import com.ch.basic.file.repository.FileRepository;
import com.ch.basic.user.dto.LoginUserDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 파일의 "인가" 테스트 — 로그인했더라도 남의 파일은 가져오거나 지울 수 없어야 한다 */
@SpringBootTest(properties = "file.upload-dir=./build/test-uploads")
@AutoConfigureMockMvc
@Transactional
class FileSecurityIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired FileRepository fileRepository;
    @Autowired EntityManager entityManager;

    @Test
    @DisplayName("내가 올린 에디터 이미지는 글을 등록할 때 내 글에 연결된다")
    void own_image_is_linked() throws Exception {
        Long fileId = uploadEditorImage(4L);
        Long communityId = write(4L, fileId);
        assertThat(refIdOf(fileId)).isEqualTo(communityId);
    }

    @Test
    @DisplayName("글을 쓰면서 남의 파일 번호를 넣어도 그 파일은 옮겨지지 않는다")
    void others_image_is_not_stolen() throws Exception {
        Long victimFile = uploadEditorImage(4L);
        Long victimPost = write(4L, victimFile);

        write(5L, victimFile);

        assertThat(refIdOf(victimFile)).isEqualTo(victimPost);
    }

    @Test
    @DisplayName("업로드 API로 남의 글 번호를 지정해 파일을 붙일 수 없다 → 400")
    void upload_with_ref_id_is_rejected() throws Exception {
        upload(5L, "a.png", "1").andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"evil.html", "evil.svg", "evil.png.HTML", "noextension"})
    @DisplayName("에디터 이미지로 이미지가 아닌 파일을 올릴 수 없다 → 400")
    void dangerous_editor_image_is_rejected(String filename) throws Exception {
        upload(4L, filename, "0").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("허용되지 않는 첨부파일이면 글도 등록되지 않는다 → 400")
    void dangerous_attachment_is_rejected() throws Exception {
        mockMvc.perform(multipart("/community/write")
                        .file(new MockMultipartFile("files", "evil.html", "image/png", "x".getBytes()))
                        .param("title", "t").param("content", "c").session(session(4L)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("이미지가 아닌 파일은 /uploads 로 열어도 화면에 표시되지 않고 다운로드된다")
    void non_image_is_served_as_attachment() throws Exception {
        Path dir = Path.of("build", "test-uploads");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("old.html"), "<script>alert(1)</script>");

        mockMvc.perform(get("/uploads/old.html"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/octet-stream"))
                .andExpect(header().string("Content-Disposition", "attachment"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    private MockHttpSession session(Long userId) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("loginUser", LoginUserDTO.builder()
                .id(userId).username("user" + userId).nickname("n" + userId).build());
        return session;
    }

    private ResultActions upload(Long userId, String filename, String refId) throws Exception {
        return mockMvc.perform(multipart("/api/files/upload")
                .file(new MockMultipartFile("files", filename, "image/png", "x".getBytes()))
                .param("refId", refId).param("refType", "COMMUNITY").param("usage", "IMAGES")
                .session(session(userId)));
    }

    private Long uploadEditorImage(Long userId) throws Exception {
        String body = upload(userId, "a.png", "0").andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get(0).path("fileId").asLong();
    }

    private Long write(Long userId, Long editorFileId) throws Exception {
        String location = mockMvc.perform(post("/community/write")
                        .param("title", "t").param("content", "c")
                        .param("editorFileIds", String.valueOf(editorFileId))
                        .session(session(userId)))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        return Long.valueOf(location.substring(location.lastIndexOf('/') + 1));
    }

    private Long refIdOf(Long fileId) {
        entityManager.flush();
        entityManager.clear();  // 벌크 UPDATE 결과를 DB에서 다시 읽기 위해
        FileEntity file = fileRepository.findById(fileId).orElseThrow();
        return file.getRefId();
    }
}
