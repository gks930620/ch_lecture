package com.test.test.jwt.repository;

import com.test.test.jwt.entity.RefreshEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshRepository  extends JpaRepository<RefreshEntity,Long> {
    void deleteByUserEntity_Username(String username);
    boolean existsByUserEntity_Username(String username);
    public void deleteByToken(String token);
    public RefreshEntity findByToken(String token);

    // 삭제한 행 수를 돌려준다. DB가 한 번에 하나씩만 지우므로, 같은 토큰으로 동시에 요청해도 1을 받는 쪽은 하나뿐이다.
    @Modifying
    @Query("delete from RefreshEntity r where r.token = :token")
    int deleteByTokenAndCount(@Param("token") String token);
}
