package com.example.market.user;

import com.example.market.user.dto.SignupForm;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 회원가입 — 비밀번호를 BCrypt로 인코딩해 저장
     *
     * @throws IllegalArgumentException 아이디 중복 시
     */
    @Transactional
    public void signup(SignupForm form) {
        if (isReservedUsername(form.getUsername())) {
            throw new IllegalArgumentException("사용할 수 없는 아이디입니다.");
        }
        if (userRepository.findByUsername(form.getUsername()).isPresent()) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }
        userRepository.save(UserEntity.builder()
                .username(form.getUsername())
                .password(passwordEncoder.encode(form.getPassword()))
                .email(form.getEmail())
                .nickname(form.getNickname())
                .build());
    }

    /**
     * 소셜 회원의 아이디는 "제공자 이름 + 회원번호"(kakao1234...)로 만들어진다.
     * 누군가 그 형식의 아이디로 먼저 일반 가입해 두면, 나중에 진짜 주인이 소셜 로그인을 할 때
     * 그 사람이 비밀번호를 아는 계정으로 들어가게 된다(계정 선점). 그래서 이 형식은 일반 가입에서 막는다.
     */
    private static boolean isReservedUsername(String username) {
        return username != null && username.matches("(?i)(kakao|google)\\d.*");
    }
}
