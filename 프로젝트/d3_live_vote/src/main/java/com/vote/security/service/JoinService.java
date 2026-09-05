package com.vote.security.service;

import com.vote.common.BusinessException;
import com.vote.security.entity.UserEntity;
import com.vote.security.model.JoinDTO;
import com.vote.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JoinService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void joinProcess(JoinDTO joinDTO) {
        // 이미 동일한 username을 가진 회원이 존재하는지?
        UserEntity find = userRepository.findByUsername(joinDTO.getUsername());
        if (find != null) {
            // GlobalExceptionHandler가 받아 409 + {code, message}로 응답
            throw new BusinessException(HttpStatus.CONFLICT, "DUPLICATE_USERNAME", "이미 있는 아이디입니다.");
        }
        UserEntity user = new UserEntity();
        user.setUsername(joinDTO.getUsername());
        user.setPassword(passwordEncoder.encode(joinDTO.getPassword()));  // DB에는 반드시 인코딩해서 저장
        user.setRoles("USER");
        userRepository.save(user);
    }
}
