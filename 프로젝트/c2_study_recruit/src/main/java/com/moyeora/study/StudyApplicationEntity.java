package com.moyeora.study;

import com.moyeora.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 스터디 신청 엔티티 — study_applications 테이블
 *
 * "누가(applicant) 어느 스터디(study)에 신청했고 지금 어떤 상태(status)인가"를 저장한다.
 * 같은 사람이 같은 스터디에 두 번 신청하지 못하도록 유니크 제약을 건다.
 */
@Entity
@Table(name = "study_applications",
        uniqueConstraints = @UniqueConstraint(columnNames = {"study_id", "applicant_id"}))
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudyApplicationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "study_id", nullable = false)
    private StudyEntity study;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id", nullable = false)
    private UserEntity applicant;

    // enum을 DB에 문자열("WAITING")로 저장 — 기본값 ORDINAL(숫자)은 순서 바뀌면 깨지므로 금물
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.WAITING;

    @Column(nullable = false)
    private LocalDateTime appliedAt;

    /** 승인 — 모임장만 호출 (Service에서 권한 확인 후) */
    public void approve() {
        this.status = ApplicationStatus.APPROVED;
    }

    /** 거절 */
    public void reject() {
        this.status = ApplicationStatus.REJECTED;
    }
}
