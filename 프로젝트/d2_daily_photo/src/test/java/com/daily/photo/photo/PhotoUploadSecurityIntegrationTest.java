package com.daily.photo.photo;

import com.daily.photo.jwt.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 사진 업로드 — 이미지가 아닌 파일(.html 등)은 올릴 수 없어야 한다 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:upload-test",
        "file.upload-dir=./build/test-uploads"
})
@AutoConfigureMockMvc
@Transactional
class PhotoUploadSecurityIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JwtUtil jwtUtil;

    @ParameterizedTest
    @ValueSource(strings = {"evil.html", "evil.svg", "evil.jpg.HTML", "noextension"})
    @DisplayName("이미지 확장자가 아니면 400 (Content-Type을 image/png로 속여도 마찬가지)")
    void non_image_is_rejected(String filename) throws Exception {
        upload(filename).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("이미지는 정상 업로드된다")
    void image_is_accepted() throws Exception {
        upload("photo.JPG").andExpect(status().is2xxSuccessful());
    }

    private ResultActions upload(String filename) throws Exception {
        return mockMvc.perform(multipart("/api/photos")
                .file(new MockMultipartFile("image", filename, "image/png", "x".getBytes()))
                .param("caption", "오늘의 한 장")
                .header("Authorization", "Bearer " + jwtUtil.createAccessToken("user1")));
    }
}
