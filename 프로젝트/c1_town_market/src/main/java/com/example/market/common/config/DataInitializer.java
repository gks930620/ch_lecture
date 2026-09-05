package com.example.market.common.config;

import com.example.market.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 초기 데이터 비밀번호 인코딩
 *
 * data.sql은 비밀번호를 평문(1234)으로 넣는다.
 * 서버 시작 시 이 클래스가 BCrypt로 자동 인코딩한다. (학습 편의용)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        userRepository.findAll().forEach(user -> {
            // BCrypt 해시는 "$2a$"로 시작 → 이미 인코딩된 비밀번호는 스킵
            if (!user.getPassword().startsWith("$2a$")) {
                user.updatePassword(passwordEncoder.encode(user.getPassword()));
                userRepository.save(user);
                log.info("시드 회원 비밀번호 인코딩 완료: {}", user.getUsername());
            }
        });
    }
}
