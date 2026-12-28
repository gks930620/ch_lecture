package com.example.market.item;

import com.example.market.user.CustomUserAccount;
import com.example.market.user.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 물품 사진 업로드 — 이미지가 아닌 파일(.html 등)은 등록할 수 없어야 한다 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:upload-test",
        "file.upload-dir=./build/test-uploads"
})
@AutoConfigureMockMvc
class ItemUploadSecurityIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @ParameterizedTest
    @ValueSource(strings = {"evil.html", "evil.svg", "evil.jpg.HTML", "noextension"})
    @DisplayName("이미지 확장자가 아니면 400 (Content-Type을 image/png로 속여도 마찬가지)")
    void non_image_is_rejected(String filename) throws Exception {
        createItem(filename).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("이미지는 정상 등록된다")
    void image_is_accepted() throws Exception {
        createItem("photo.JPG").andExpect(status().is3xxRedirection());
    }

    private ResultActions createItem(String filename) throws Exception {
        CustomUserAccount user = CustomUserAccount.from(userRepository.findByUsername("user1").orElseThrow());
        return mockMvc.perform(multipart("/items/new")
                .file(new MockMultipartFile("image", filename, "image/png", "x".getBytes()))
                .param("title", "테스트 물품").param("price", "1000")
                .param("description", "설명입니다").param("category", "BOOK")
                .with(authentication(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()))));
    }
}
