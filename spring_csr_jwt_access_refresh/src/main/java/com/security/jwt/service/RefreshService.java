package com.security.jwt.service;


import com.security.jwt.JwtUtil;
import com.security.jwt.entity.RefreshEntity;
import com.security.jwt.repository.RefreshRepository;
import com.security.jwt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefreshService {
    private final RefreshRepository refreshRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    // 토큰이 DB에 존재하는지 확인 (Controller에서 Entity 대신 boolean 사용)
    @Transactional(readOnly = true)
    public boolean existsByToken(String token) {
        return refreshRepository.findByToken(token) != null;
    }

    // Refresh Token 저장 (토큰에서 username 추출 → UserEntity 조회 → 저장)
    @Transactional
    public void saveRefresh(String token) {
        RefreshEntity refreshEntity = new RefreshEntity();
        String username = jwtUtil.extractUsername(token);
        refreshEntity.setUserEntity(userRepository.findByUsername(username));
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
