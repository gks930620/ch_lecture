package com.ch.basic.user;

import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** 로그인한 뒤 세션에 무엇이 저장되는지 확인 */
@SpringBootTest
@AutoConfigureMockMvc
class SessionPrincipalIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("세션에 비밀번호(해시)가 남지 않는다")
    void password_is_not_kept_in_session() throws Exception {
        CustomUserAccount account = (CustomUserAccount) login().getAuthentication().getPrincipal();

        assertThat(account.getUsername()).isEqualTo("user1");
        assertThat(account.getPassword()).isNull();
    }

    @Test
    @DisplayName("세션에 저장된 로그인 정보는 직렬화할 수 있다")
    void session_principal_is_serializable() throws Exception {
        SecurityContext context = login();

        assertThatCode(() -> new ObjectOutputStream(new ByteArrayOutputStream()).writeObject(context))
                .doesNotThrowAnyException();
    }

    private SecurityContext login() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/loginProc")
                .param("username", "user1").param("password", "test1234").session(session));
        return (SecurityContext) session.getAttribute("SPRING_SECURITY_CONTEXT");
    }
}
