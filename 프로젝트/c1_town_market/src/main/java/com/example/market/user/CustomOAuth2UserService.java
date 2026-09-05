package com.example.market.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * 카카오 OAuth2 로그인 처리 서비스
 *
 * 동작 흐름:
 *   1) Security가 인가코드 → access_token 교환 (자동)
 *   2) super.loadUser()가 카카오에서 사용자 정보를 받아옴
 *   3) 카카오 attributes → UserEntity 변환
 *   4) DB에 없으면 저장 (첫 로그인 = 자동 회원가입)
 *
 * 카카오 attributes 구조:
 * {
 *     "id": 1234567890,
 *     "properties": { "nickname": "홍길동" }
 * }
 */
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Transactional
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        Map<String, Object> attributes = oAuth2User.getAttributes();

        // 카카오 id는 숫자(Long 또는 Integer)로 오므로 String.valueOf로 안전하게 문자열 변환
        String kakaoId = String.valueOf(attributes.get("id"));

        // 닉네임 (동의항목에 따라 없을 수 있음 → 기본값 처리)
        String nickname = "카카오사용자";
        Object properties = attributes.get("properties");
        if (properties instanceof Map<?, ?> props && props.get("nickname") != null) {
            nickname = String.valueOf(props.get("nickname"));
        }

        // username은 "kakao" + 카카오id로 만들어 폼 회원과 겹치지 않게 한다
        String username = "kakao" + kakaoId;

        UserEntity user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            user = userRepository.save(UserEntity.builder()
                    .username(username)
                    .password("oauth2user")  // 폼 로그인 검증에 쓰이지 않는 NOT NULL 채우기용 더미값
                    .nickname(nickname)
                    .provider("kakao")
                    .roles("USER")
                    .build());
        }

        return CustomUserAccount.of(user, attributes);
    }
}
