package com.security.jwt;

import com.security.jwt.entity.UserEntity;
import com.security.jwt.repository.UserRepository;
import com.security.jwt.service.CustomOAuth2UserService;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * 소셜 계정 선점(pre-hijacking) 방지 테스트.
 *
 * 소셜 회원의 아이디는 "kakao" + 회원번호로 만들어진다. 공격자가 그 아이디로 먼저 일반 가입해 두면,
 * 나중에 진짜 주인이 카카오 로그인을 했을 때 공격자가 비밀번호를 아는 계정으로 들어가게 된다.
 */
@SpringBootTest(properties = {
        "jwt.secret=test-secret-key-only-for-junit-0123456789",
        "KAKAO_CLIENT_ID=test", "GOOGLE_CLIENT_ID=test", "GOOGLE_CLIENT_SECRET=test"
})
@AutoConfigureMockMvc
@Transactional
class SocialAccountSecurityIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    CustomOAuth2UserService customOAuth2UserService;

    // 카카오 사용자 정보 API를 흉내 내는 서버
    private HttpServer fakeKakao;

    @BeforeEach
    void startFakeKakao() throws Exception {
        byte[] body = """
                {"id":4663000000001,"properties":{"nickname":"진짜주인"},
                 "kakao_account":{"email":"owner@example.com","profile":{"nickname":"진짜주인"}}}
                """.getBytes(StandardCharsets.UTF_8);
        fakeKakao = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        fakeKakao.createContext("/me", exchange -> {
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        fakeKakao.start();
    }

    @AfterEach
    void stopFakeKakao() {
        fakeKakao.stop(0);
    }

    @ParameterizedTest
    @ValueSource(strings = {"kakao4663000000001", "KAKAO4663000000001", "google1234567890"})
    @DisplayName("소셜 회원 형식의 아이디로는 일반 가입할 수 없다")
    void signup_with_social_style_username_is_rejected(String username) throws Exception {
        mockMvc.perform(post("/api/join").contentType("application/json").content(
                "{\"username\":\"" + username + "\",\"password\":\"pass1234\",\"email\":\"attacker@example.com\",\"nickname\":\"공격자\"}"));

        assertThat(userRepository.findByUsername(username)).isNull();
    }

    @Test
    @DisplayName("같은 아이디의 일반 계정이 이미 있으면, 카카오 로그인이 그 계정으로 연결되지 않는다")
    void social_login_is_not_linked_to_existing_local_account() {
        String username = "kakao4663000000001";
        UserEntity attacker = new UserEntity();
        attacker.setUsername(username);
        attacker.setPassword("x");
        attacker.setNickname("공격자");
        userRepository.save(attacker);

        assertThatThrownBy(() -> customOAuth2UserService.loadUser(kakaoRequest()))
                .isInstanceOf(OAuth2AuthenticationException.class);
    }

    @Test
    @DisplayName("정상적인 카카오 회원은 처음에도, 다시 로그인할 때도 같은 계정으로 들어간다")
    void genuine_social_user_can_login_repeatedly() {
        String first = customOAuth2UserService.loadUser(kakaoRequest()).getName();
        long count = userRepository.count();
        String second = customOAuth2UserService.loadUser(kakaoRequest()).getName();

        assertThat(second).isEqualTo(first);
        assertThat(userRepository.count()).isEqualTo(count);
    }

    private OAuth2UserRequest kakaoRequest() {
        ClientRegistration kakao = ClientRegistration.withRegistrationId("kakao")
                .clientId("test")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("http://localhost/callback")
                .authorizationUri("http://localhost/authorize")
                .tokenUri("http://localhost/token")
                .userInfoUri("http://localhost:" + fakeKakao.getAddress().getPort() + "/me")
                .userNameAttributeName("id")
                .build();
        OAuth2AccessToken token = new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER, "token", Instant.now(), Instant.now().plusSeconds(60));
        return new OAuth2UserRequest(kakao, token);
    }
}
