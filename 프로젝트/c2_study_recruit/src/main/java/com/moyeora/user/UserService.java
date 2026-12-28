package com.moyeora.user;

import com.moyeora.user.dto.SignupForm;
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
     * 회원 가입 — 비밀번호를 BCrypt로 인코딩하여 저장
     *
     * @throws IllegalArgumentException 중복 아이디
     */
    @Transactional
    public void signup(SignupForm form) {
        if (OAuthProvider.isReservedUsername(form.getUsername())) {
            throw new IllegalArgumentException("사용할 수 없는 아이디입니다.");
        }
        if (userRepository.findByUsername(form.getUsername()).isPresent()) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        UserEntity user = UserEntity.builder()
                .username(form.getUsername())
                .password(passwordEncoder.encode(form.getPassword()))
                .email(form.getEmail())
                .nickname(form.getNickname())
                .build();
        userRepository.save(user);
    }
}
