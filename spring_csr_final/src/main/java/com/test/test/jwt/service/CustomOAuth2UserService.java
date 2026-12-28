package com.test.test.jwt.service;

import com.test.test.jwt.entity.UserEntity;
import com.test.test.jwt.model.CustomUserAccount;
import com.test.test.jwt.model.OAuthProvider;
import com.test.test.jwt.model.UserDTO;
import com.test.test.jwt.repository.UserRepository;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Transactional
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oAuth2User.getAttributes();
        // 1. 제공자별 엔티티 생성 로직 호출 (ENUM 활용)
        OAuthProvider currentLoginProvider = OAuthProvider.from(registrationId);

        UserDTO oauth2UseDTO = currentLoginProvider.toUserEntity(attributes, passwordEncoder);
        UserEntity extractUser = oauth2UseDTO.toEntity();

        // 2. DB 조회 (Optional 사용)
        UserEntity userEntity = userRepository.findByUsername(extractUser.getUsername())
            .orElse(null);

        if (userEntity == null) {  //처음 로그인이면...
            // 3-1. 신규 유저: 저장
            userEntity = userRepository.save(extractUser);
        } else if (!registrationId.equals(userEntity.getProvider())) {
            // 아이디는 같은데 이 제공자로 가입한 계정이 아니다 → 누군가 미리 만들어 둔 계정일 수 있으므로 연결하지 않는다
            throw new OAuth2AuthenticationException(new OAuth2Error("account_conflict"),
                    "같은 아이디의 일반 계정이 이미 있습니다.");
        } else {
            // 3-2. 기존 유저: 정보 업데이트 (이메일, 닉네임 등 변경 대비)
            userEntity.setEmail(extractUser.getEmail());
            userEntity.setNickname(extractUser.getNickname());
        }
        UserDTO userDTO = UserDTO.from(userEntity);
        return new CustomUserAccount(userDTO, attributes);
    }

}