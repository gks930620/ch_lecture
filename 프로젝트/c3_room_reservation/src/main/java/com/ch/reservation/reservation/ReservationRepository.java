package com.ch.reservation.reservation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {

    /** 그리드 화면용 — 특정 날짜의 예약 전부 */
    List<ReservationEntity> findByDate(LocalDate date);

    /** 중복 예약 사전 조회 — 같은 강의실·날짜·시간에 이미 예약이 있는지 */
    boolean existsByRoomNameAndDateAndStartHour(String roomName, LocalDate date, int startHour);

    /** 학생 하루 최대 2시간 규칙 검사용 — 그 날짜에 이 사용자가 잡은 예약 수 */
    long countByUserIdAndDate(Long userId, LocalDate date);

    /** 내 예약 목록 — 최근 날짜부터 */
    List<ReservationEntity> findByUserIdOrderByDateDescStartHourAsc(Long userId);

    /** 관리자 전체 예약 목록 — 최근 날짜부터 */
    List<ReservationEntity> findAllByOrderByDateDescStartHourAsc();
}
