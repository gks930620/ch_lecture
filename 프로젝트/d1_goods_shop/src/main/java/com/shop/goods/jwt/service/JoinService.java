package com.shop.goods.jwt.service;

import com.shop.goods.common.ShopException;
import com.shop.goods.jwt.entity.UserEntity;
import com.shop.goods.jwt.model.JoinDTO;
import com.shop.goods.jwt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JoinService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void joinProcess(JoinDTO joinDTO) {
        // 이미 동일한 username을 가진 회원이 존재하는지 확인
        UserEntity find = userRepository.findByUsername(joinDTO.getUsername());
        if (find != null) {
            throw new ShopException(HttpStatus.CONFLICT, "DUPLICATE_USERNAME", "이미 사용 중인 아이디입니다.");
        }

        UserEntity user = new UserEntity();
        user.setUsername(joinDTO.getUsername());
        user.setPassword(passwordEncoder.encode(joinDTO.getPassword())); // DB에는 반드시 인코딩해서 저장
        user.setRoles("ROLE_USER");  // 가입 회원은 일반 회원. 관리자는 시드 데이터(admin)로만 존재

        userRepository.save(user);
    }
}
