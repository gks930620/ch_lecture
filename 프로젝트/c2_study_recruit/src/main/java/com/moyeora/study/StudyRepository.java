package com.moyeora.study;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 모집글 Repository — 쿼리 메서드만으로 충분 (QueryDSL 불필요)
 */
@Repository
public interface StudyRepository extends JpaRepository<StudyEntity, Long> {

    // 목록: 최신 글부터
    List<StudyEntity> findAllByOrderByIdDesc();

    // 내가 모임장인 스터디들
    List<StudyEntity> findAllByOwnerIdOrderByIdDesc(Long ownerId);

    // 채팅 입장 검증용: 이 스터디의 모임장이 이 username인가?
    boolean existsByIdAndOwnerUsername(Long studyId, String username);
}
