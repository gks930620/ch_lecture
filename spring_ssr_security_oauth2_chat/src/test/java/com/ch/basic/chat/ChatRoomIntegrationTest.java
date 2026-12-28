package com.ch.basic.chat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ChatRoomIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ChatRoomRepository chatRoomRepository;

    @Test
    @DisplayName("이름이 비었거나 너무 긴 방은 만들어지지 않고 안내 문구가 나온다")
    void invalid_room_name_is_rejected() throws Exception {
        long before = chatRoomRepository.count();
        for (String name : new String[]{"   ", "가".repeat(51)}) {
            mockMvc.perform(post("/chat/rooms").param("roomName", name).session(login()))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(flash().attributeExists("error"));
        }
        assertThat(chatRoomRepository.count()).isEqualTo(before);
    }

    @Test
    @DisplayName("없는 방에 들어가면 500이 아니라 404")
    void missing_room_is_not_found() throws Exception {
        mockMvc.perform(get("/chat/rooms/999999").session(login())).andExpect(status().isNotFound());
    }

    private MockHttpSession login() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/loginProc").param("username", "user1").param("password", "test1234").session(session));
        return session;
    }
}
