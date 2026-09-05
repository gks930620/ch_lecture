package com.ch.reservation.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Security가 로그인 시 자동 호출하는 서비스 (개발자가 직접 호출하지 않음)
 *
 * 동작 흐름:
 *   1) 로그인 폼 제출 → Security가 /loginProc 요청을 가로챔
 *   2) loadUserByUsername(username) 자동 호출 → DB 조회
 *   3) 반환된 UserDetails의 password와 입력 password를 BCrypt로 비교
 *   4) 일치 → 세션에 인증 정보 저장 / 불일치 → /login?error 리다이렉트
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity userEntity = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username));

        return CustomUserAccount.from(userEntity);
    }
}
