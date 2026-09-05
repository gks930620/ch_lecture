package com.daily.photo.jwt.service;

import com.daily.photo.jwt.entity.UserEntity;
import com.daily.photo.jwt.model.JoinDTO;
import com.daily.photo.jwt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JoinService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // 가입 성공이면 true, 이미 있는 아이디면 false (컨트롤러가 이 결과로 응답을 구분한다)
    public boolean joinProcess(JoinDTO joinDTO) {
        //db에 이미 동일한 username을 가진 회원이 존재하는지?
        UserEntity find = userRepository.findByUsername(joinDTO.getUsername());
        if (find != null) {
            return false;   //중복 아이디 → 컨트롤러가 409로 응답
        }
        UserEntity user = new UserEntity();
        user.setUsername(joinDTO.getUsername());
        user.setPassword(passwordEncoder.encode(joinDTO.getPassword()));  //DB에는 반드시 인코딩해서 저장
        user.setRoles("USER");

        userRepository.save(user);
        return true;
    }
}
