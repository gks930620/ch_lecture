package com.test.test.jwt.service;


import com.test.test.common.exception.EntityNotFoundException;
import com.test.test.jwt.JwtUtil;
import com.test.test.jwt.entity.RefreshEntity;
import com.test.test.jwt.entity.UserEntity;
import com.test.test.jwt.repository.RefreshRepository;
import com.test.test.jwt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefreshService {
    private final RefreshRepository refreshRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;


    @Transactional(readOnly = true)
    public RefreshEntity getRefresh(String token) {
        return refreshRepository.findByToken(token);
    }

    @Transactional
    public void saveRefresh(String token) {
        String username = jwtUtil.extractUsername(token);
        refreshRepository.deleteByUserEntity_Username(username);

        RefreshEntity refreshEntity = new RefreshEntity();
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> EntityNotFoundException.of("User", username));
        refreshEntity.setUserEntity(user);
        refreshEntity.setToken(token);
        refreshRepository.save(refreshEntity);
    }

    /**
     * 토큰 교체(Rotation): 기존 refresh 토큰을 폐기하고 새 토큰을 저장한다.
     *
     * 삭제와 저장을 한 트랜잭션으로 묶는 이유
     *   - 저장이 실패하면 삭제도 취소된다 → 사용자가 갑자기 로그아웃되지 않는다
     *   - 같은 토큰으로 동시에 요청이 와도 실제로 삭제에 성공한 한 쪽만 새 토큰을 받는다
     *
     * @return 교체에 성공하면 true, 이미 다른 요청이 사용한 토큰이면 false
     */
    @Transactional
    public boolean rotate(String oldToken, String newToken) {
        if (refreshRepository.deleteByTokenAndCount(oldToken) == 0) {
            return false;
        }
        saveRefresh(newToken);
        return true;
    }

    @Transactional
    public void deleteRefresh(String token) {
        refreshRepository.deleteByToken(token);
    }
}
