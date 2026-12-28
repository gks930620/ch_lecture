package com.security.jwt.service;

import com.security.jwt.entity.UserEntity;
import com.security.jwt.model.JoinDTO;
import com.security.jwt.model.OAuthProvider;
import com.security.jwt.repository.UserRepository;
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
        if (OAuthProvider.isReservedUsername(joinDTO.getUsername())) {
            return false;   //소셜 회원 전용 형식(kakao123.., google123..)은 일반 가입 불가
        }
        //db에 이미 동일한 username을 가진 회원이 존재하는지?
        UserEntity find = userRepository.findByUsername(joinDTO.getUsername());
        if(find!=null) {
            return false;   //중복 아이디 → 컨트롤러가 409로 응답
        }
        UserEntity user = new UserEntity();
        user.setUsername(joinDTO.getUsername());
        user.setPassword(passwordEncoder.encode(joinDTO.getPassword()));  //DB에 저장될 때는 반드시 encoding되서 저장되어야한다.
        user.setRoles("USER");     //hasAuthority("USER") 에 맞게 USER로 세팅

        userRepository.save(user);
        return true;
    }
}