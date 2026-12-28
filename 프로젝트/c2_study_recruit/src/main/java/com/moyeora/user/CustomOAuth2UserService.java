package com.moyeora.user;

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

/**
 * OAuth2 로그인 처리 서비스 — Security가 자동으로 호출
 *
 * 동작 흐름:
 *   1) Security가 인가코드 → access_token 교환 (자동)
 *   2) Security가 access_token으로 유저정보 요청 (자동, super.loadUser())
 *   3) attributes → UserEntity 변환 (OAuthProvider enum)
 *   4) DB에 없으면 저장 (첫 로그인 = 자동 회원가입)
 *   5) CustomUserAccount 반환 → Security가 세션에 저장
 *
 * ※ .env에 카카오/구글 키가 없으면 이 클래스는 호출될 일이 없다 (버튼만 동작 안 함).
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

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oAuth2User.getAttributes();

        OAuthProvider currentProvider = OAuthProvider.from(registrationId);
        UserEntity userEntity = currentProvider.toUserEntity(attributes, passwordEncoder);

        UserEntity existingUser = userRepository.findByUsername(userEntity.getUsername()).orElse(null);
        if (existingUser == null) {
            userRepository.save(userEntity);
            existingUser = userEntity;
        } else if (!registrationId.equals(existingUser.getProvider())) {
            // 아이디는 같은데 이 제공자로 가입한 계정이 아니다 → 누군가 미리 만들어 둔 계정일 수 있으므로 연결하지 않는다
            throw new OAuth2AuthenticationException(new OAuth2Error("account_conflict"),
                    "같은 아이디의 일반 계정이 이미 있습니다.");
        }

        return CustomUserAccount.of(existingUser, attributes);
    }
}
