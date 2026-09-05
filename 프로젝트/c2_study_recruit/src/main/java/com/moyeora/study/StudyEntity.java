package com.moyeora.study;

import com.moyeora.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 스터디 모집글 엔티티 — studies 테이블
 *
 * 스펙(C-2 고정 상황): 모집글에는 주제 / 정원(2~10명) / 모집 마감일이 반드시 있다.
 *   - 주제      → title (+ 자세한 소개는 description)
 *   - 정원      → capacity (모임장 포함 총 인원 — 이 프로젝트에서 정한 규칙, README 참고)
 *   - 모집 마감일 → deadline (지나면 "모집마감" 표시 + 신청 불가)
 */
@Entity
@Table(name = "studies")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 모임장 (모집글 작성자)
    // fetch = LAZY: 스터디를 조회할 때 모임장 정보는 실제로 쓸 때만 SELECT (성능 기본기)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private UserEntity owner;

    @Column(nullable = false)
    private String title;        // 스터디 주제

    @Column(nullable = false, length = 2000)
    private String description;  // 소개 (모임 방식, 일정 등)

    @Column(nullable = false)
    private Integer capacity;    // 정원 2~10명 (값 검증은 StudyForm의 @Min/@Max에서)

    @Column(nullable = false)
    private LocalDate deadline;  // 모집 마감일 (이 날짜까지 신청 가능)

    @Column(nullable = false)
    private LocalDateTime createdAt;

    /** 모집글 수정 */
    public void update(String title, String description, Integer capacity, LocalDate deadline) {
        this.title = title;
        this.description = description;
        this.capacity = capacity;
        this.deadline = deadline;
    }

    /** 마감일이 지났는가? (오늘까지는 신청 가능, 내일부터 "모집마감") */
    public boolean isClosed(LocalDate today) {
        return deadline.isBefore(today);
    }
}
