package com.example.market.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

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
    // OAuth2 가입자의 password 컬럼을 "로그인에 쓸 수 없는 랜덤값"으로 채우기 위해 필요
    private final PasswordEncoder passwordEncoder;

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
                    // OAuth2 사용자는 폼 로그인 비밀번호를 쓰지 않지만 password 컬럼이 NOT NULL이라 값은 채워야 한다.
                    // "oauth2user" 같은 고정 문자열을 넣으면, 그 값이 어딘가에서 BCrypt로 인코딩되는 순간
                    // "아이디 kakao123.. / 비번 oauth2user"로 폼 로그인이 뚫린다(누구나 아는 비밀번호가 되므로).
                    // → 아무도 모르는 랜덤값(UUID)을 인코딩해서 넣는다. 로그인에 쓸 수 없는 비밀번호가 된다.
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .nickname(nickname)
                    .provider("kakao")
                    .roles("USER")
                    .build());
        } else if (!"kakao".equals(user.getProvider())) {
            // 아이디는 같은데 카카오로 가입한 계정이 아니다 → 누군가 미리 만들어 둔 계정일 수 있으므로 연결하지 않는다
            throw new OAuth2AuthenticationException(new OAuth2Error("account_conflict"),
                    "같은 아이디의 일반 계정이 이미 있습니다.");
        }

        return CustomUserAccount.of(user, attributes);
    }
}
