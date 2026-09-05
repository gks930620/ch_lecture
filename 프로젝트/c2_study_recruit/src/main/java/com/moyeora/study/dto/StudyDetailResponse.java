package com.moyeora.study.dto;

import com.moyeora.study.ApplicationStatus;
import com.moyeora.study.StudyEntity;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 모집글 상세 화면용 DTO
 *
 * 화면 분기에 필요한 "보는 사람 기준" 정보까지 담는다:
 *   - owner:      내가 모임장인가 (수정/삭제/신청자 관리 버튼)
 *   - myStatus:   내 신청 상태 (null이면 신청 안 함)
 *   - chatMember: 채팅방에 들어갈 수 있는가 (모임장 or 승인된 참여자)
 */
@Getter
@Builder
public class StudyDetailResponse {

    private Long id;
    private String title;
    private String description;
    private String ownerNickname;
    private Integer capacity;
    private long memberCount;              // 모임장 포함 현재 인원
    private LocalDate deadline;
    private long dday;
    private boolean closed;
    private boolean imminent;
    private boolean full;
    private LocalDateTime createdAt;
    private List<String> participantNicknames;  // 모임장 + 승인된 참여자 닉네임

    // ── 보는 사람(로그인 사용자) 기준 ──
    private boolean owner;                 // 내가 모임장인가
    private ApplicationStatus myStatus;    // 내 신청 상태 (신청 안 했으면 null)
    private boolean chatMember;            // 채팅방 입장 가능 여부

    public static StudyDetailResponse from(StudyEntity study, long approvedCount, LocalDate today,
                                           List<String> participantNicknames,
                                           boolean owner, ApplicationStatus myStatus) {
        long dday = ChronoUnit.DAYS.between(today, study.getDeadline());
        long memberCount = approvedCount + 1;
        return StudyDetailResponse.builder()
                .id(study.getId())
                .title(study.getTitle())
                .description(study.getDescription())
                .ownerNickname(study.getOwner().getNickname())
                .capacity(study.getCapacity())
                .memberCount(memberCount)
                .deadline(study.getDeadline())
                .dday(dday)
                .closed(study.isClosed(today))
                .imminent(!study.isClosed(today) && dday <= 3)
                .full(memberCount >= study.getCapacity())
                .createdAt(study.getCreatedAt())
                .participantNicknames(participantNicknames)
                .owner(owner)
                .myStatus(myStatus)
                .chatMember(owner || myStatus == ApplicationStatus.APPROVED)
                .build();
    }
}
