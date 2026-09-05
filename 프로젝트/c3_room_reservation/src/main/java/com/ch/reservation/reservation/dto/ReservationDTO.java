package com.ch.reservation.reservation.dto;

import com.ch.reservation.reservation.ReservationEntity;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

/**
 * 예약 목록(내 예약 / 관리자 전체 조회)용 DTO
 * Entity를 템플릿에 직접 넘기지 않고 화면에 필요한 값만 담는다.
 */
@Getter
@Builder
public class ReservationDTO {

    private Long id;
    private String roomName;
    private LocalDate date;
    private int startHour;
    private String username;   // 예약자 로그인 ID (관리자 화면용)
    private String nickname;   // 예약자 이름

    public static ReservationDTO from(ReservationEntity entity) {
        return ReservationDTO.builder()
                .id(entity.getId())
                .roomName(entity.getRoomName())
                .date(entity.getDate())
                .startHour(entity.getStartHour())
                .username(entity.getUser().getUsername())
                .nickname(entity.getUser().getNickname())
                .build();
    }
}
