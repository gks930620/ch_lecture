package com.ch.basic;

import com.ch.basic.community.CommunityEntity;
import com.ch.basic.community.repository.CommunityRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RequestHandlingIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired CommunityRepository communityRepository;
    @Autowired EntityManager entityManager;

    @Test
    @DisplayName("주소의 숫자 자리에 글자가 오면 서버 오류(500)가 아니라 잘못된 요청(400)이다")
    void type_mismatch_is_bad_request() throws Exception {
        mockMvc.perform(get("/community/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error"));
    }

    @Test
    @DisplayName("API에서 필수 파라미터가 빠지면 400을 JSON으로 응답한다")
    void missing_parameter_in_api_is_bad_request_json() throws Exception {
        mockMvc.perform(get("/api/files"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("글을 조회하면 조회수만 오르고 수정일시는 그대로다")
    void viewing_increases_only_view_count() throws Exception {
        CommunityEntity before = find(1L);
        int viewCount = before.getViewCount();
        LocalDateTime updatedAt = before.getUpdatedAt();

        mockMvc.perform(get("/community/1")).andExpect(status().isOk());

        CommunityEntity after = find(1L);
        assertThat(after.getViewCount()).isEqualTo(viewCount + 1);
        assertThat(after.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    @DisplayName("수정 화면을 여는 것은 조회수에 포함되지 않는다")
    void opening_edit_form_does_not_increase_view_count() throws Exception {
        int viewCount = find(1L).getViewCount();
        MockHttpSession session = login(new MockHttpSession());

        mockMvc.perform(get("/community/1/edit").session(session)).andExpect(status().isOk());

        assertThat(find(1L).getViewCount()).isEqualTo(viewCount);
    }

    @Test
    @DisplayName("없는 글은 404")
    void missing_community_is_not_found() throws Exception {
        mockMvc.perform(get("/community/999999")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("로그인하면 세션 ID가 바뀐다 (세션 고정 공격 방지)")
    void session_id_changes_on_login() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String before = session.getId();

        login(session);

        assertThat(session.getId()).isNotEqualTo(before);
    }

    private MockHttpSession login(MockHttpSession session) throws Exception {
        mockMvc.perform(post("/login").param("username", "user1").param("password", "test1234").session(session))
                .andExpect(status().is3xxRedirection());
        return session;
    }

    private CommunityEntity find(Long id) {
        entityManager.flush();
        entityManager.clear();
        return communityRepository.findById(id).orElseThrow();
    }
}
