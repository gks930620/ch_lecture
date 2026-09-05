package com.moyeora.study.dto;

import com.moyeora.study.StudyEntity;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * 모집글 목록 화면용 DTO
 *
 * 마감 표시 규칙 (스펙):
 *   - 마감일이 지나면 "모집마감"          → closed
 *   - 마감이 3일 이내로 다가오면 "마감임박" → imminent (D-3 이내)
 */
@Getter
@Builder
public class StudyListResponse {

    private Long id;
    private String title;
    private String ownerNickname;
    private Integer capacity;      // 정원 (모임장 포함)
    private long memberCount;      // 현재 인원 = 모임장(1) + 승인된 참여자 수
    private LocalDate deadline;
    private long dday;             // 마감까지 남은 일수 (0 = 오늘 마감)
    private boolean closed;        // 마감일 지남 → "모집마감"
    private boolean imminent;      // D-3 이내 → "마감임박"
    private boolean full;          // 정원 참 → 신청 불가

    public static StudyListResponse from(StudyEntity study, long approvedCount, LocalDate today) {
        long dday = ChronoUnit.DAYS.between(today, study.getDeadline());
        long memberCount = approvedCount + 1;   // 모임장 포함
        return StudyListResponse.builder()
                .id(study.getId())
                .title(study.getTitle())
                .ownerNickname(study.getOwner().getNickname())
                .capacity(study.getCapacity())
                .memberCount(memberCount)
                .deadline(study.getDeadline())
                .dday(dday)
                .closed(study.isClosed(today))
                .imminent(!study.isClosed(today) && dday <= 3)
                .full(memberCount >= study.getCapacity())
                .build();
    }
}
