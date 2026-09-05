package com.moyeora.study;

/**
 * 신청 상태 — 스펙의 고정 흐름: 신청(대기) → 모임장이 승인/거절
 *
 * "상태를 가진 도메인"을 enum으로 표현하면
 * 문자열 비교("WAITING".equals(...)) 대신 타입 안전하게 분기할 수 있다.
 */
public enum ApplicationStatus {

    WAITING("대기중"),
    APPROVED("승인됨"),
    REJECTED("거절됨");

    private final String label;   // 화면 표시용 한국어 이름

    ApplicationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
