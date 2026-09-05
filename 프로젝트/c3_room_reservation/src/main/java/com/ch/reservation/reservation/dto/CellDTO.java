package com.ch.reservation.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 그리드의 "예약된 칸" 하나를 그리기 위한 DTO
 * 키 "강의실-시간"(예: "A-10")으로 Map에 담아 템플릿에 전달한다.
 */
@Getter
@AllArgsConstructor
public class CellDTO {

    private Long reservationId;
    private String maskedNickname;  // 이름 일부만 표시 (예: "김**")
    private boolean mine;           // 내 예약인지 (내 예약 칸은 강조 표시)
}
