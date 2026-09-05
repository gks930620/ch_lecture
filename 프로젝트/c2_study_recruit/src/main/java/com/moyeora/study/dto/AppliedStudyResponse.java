package com.moyeora.study.dto;

import com.moyeora.study.ApplicationStatus;
import com.moyeora.study.StudyApplicationEntity;
import lombok.Builder;
import lombok.Getter;

/**
 * 내 스터디 화면 — "내가 신청한 스터디" 한 건
 */
@Getter
@Builder
public class AppliedStudyResponse {

    private Long studyId;
    private String title;
    private String ownerNickname;
    private ApplicationStatus status;   // 대기중/승인됨/거절됨

    public static AppliedStudyResponse from(StudyApplicationEntity application) {
        return AppliedStudyResponse.builder()
                .studyId(application.getStudy().getId())
                .title(application.getStudy().getTitle())
                .ownerNickname(application.getStudy().getOwner().getNickname())
                .status(application.getStatus())
                .build();
    }
}
