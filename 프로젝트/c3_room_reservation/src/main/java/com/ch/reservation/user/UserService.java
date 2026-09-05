package com.ch.reservation.user;

import com.ch.reservation.user.dto.SignupForm;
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
     * 회원가입 — 가입하는 사람은 무조건 학생(ROLE_STUDENT)
     * 관리자 계정은 초기 데이터(data.sql)로만 만든다.
     * (가입 폼에 role을 받는 입력을 두면, 폼을 조작해 관리자로 가입하는 구멍이 생긴다)
     *
     * @throws IllegalArgumentException 중복된 아이디가 존재할 경우
     */
    @Transactional
    public void signup(SignupForm form) {
        if (userRepository.findByUsername(form.getUsername()).isPresent()) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        UserEntity user = UserEntity.builder()
                .username(form.getUsername())
                .password(passwordEncoder.encode(form.getPassword()))  // BCrypt 인코딩
                .nickname(form.getNickname())
                .role("ROLE_STUDENT")   // 서버에서 고정 — 클라이언트가 정하게 두지 않는다
                .build();
        userRepository.save(user);
    }
}
