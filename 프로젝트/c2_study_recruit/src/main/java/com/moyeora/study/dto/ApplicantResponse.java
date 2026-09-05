package com.moyeora.study.dto;

import com.moyeora.study.ApplicationStatus;
import com.moyeora.study.StudyApplicationEntity;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 신청자 관리 화면(모임장 전용)용 DTO — 신청 한 건
 */
@Getter
@Builder
public class ApplicantResponse {

    private Long applicationId;        // 승인/거절 버튼이 가리킬 신청 ID
    private String applicantNickname;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;

    public static ApplicantResponse from(StudyApplicationEntity application) {
        return ApplicantResponse.builder()
                .applicationId(application.getId())
                .applicantNickname(application.getApplicant().getNickname())
                .status(application.getStatus())
                .appliedAt(application.getAppliedAt())
                .build();
    }
}
