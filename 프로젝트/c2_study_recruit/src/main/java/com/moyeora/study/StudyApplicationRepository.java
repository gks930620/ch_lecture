package com.moyeora.study;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 스터디 신청 Repository
 *
 * 메서드 이름의 StudyId / ApplicantId / ApplicantUsername 은
 * 연관 엔티티(study, applicant)의 필드를 타고 들어가는 쿼리 메서드 문법이다.
 * 예: countByStudyIdAndStatus → WHERE study_id = ? AND status = ?
 */
@Repository
public interface StudyApplicationRepository extends JpaRepository<StudyApplicationEntity, Long> {

    // 특정 스터디의 신청 목록 (신청자 관리 화면)
    List<StudyApplicationEntity> findAllByStudyIdOrderByIdAsc(Long studyId);

    // 내가 신청한 스터디들 (내 스터디 화면)
    List<StudyApplicationEntity> findAllByApplicantIdOrderByIdDesc(Long applicantId);

    // 중복 신청 확인
    Optional<StudyApplicationEntity> findByStudyIdAndApplicantId(Long studyId, Long applicantId);

    // 승인 인원 수 — 정원이 찼는지 계산할 때 사용
    long countByStudyIdAndStatus(Long studyId, ApplicationStatus status);

    // 채팅 입장 검증용: 이 username이 이 스터디의 승인된 참여자인가?
    boolean existsByStudyIdAndApplicantUsernameAndStatus(Long studyId, String username, ApplicationStatus status);
}
