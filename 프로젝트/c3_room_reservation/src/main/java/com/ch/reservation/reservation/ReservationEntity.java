package com.ch.reservation.reservation;

import com.ch.reservation.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * 예약 엔티티 — reservations 테이블
 *
 * 한 건 = 강의실 하나 + 날짜 하나 + 1시간짜리 칸 하나.
 * startHour가 10이면 10:00~11:00 예약이라는 뜻.
 *
 * uniqueConstraints: 같은 강의실·같은 날짜·같은 시간에 두 건이 INSERT되면 DB가 거부한다.
 *   서비스에서 미리 조회(existsBy...)로 걸러도, 두 요청이 "동시에" 들어오면
 *   둘 다 조회를 통과할 수 있다 → 마지막 안전망은 DB 유니크 제약이다.
 */
@Entity
@Table(name = "reservations",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_room_date_hour",
                columnNames = {"room_name", "reservation_date", "start_hour"}))
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_name", nullable = false)
    private String roomName;           // "A", "B", "C"

    @Column(name = "reservation_date", nullable = false)
    private LocalDate date;            // 예약 날짜

    @Column(name = "start_hour", nullable = false)
    private int startHour;             // 시작 시각 (9~21 → 9는 09:00~10:00 칸)

    // 예약한 사용자 — 지연 로딩(LAZY): 필요할 때만 users 테이블 조회
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
}
