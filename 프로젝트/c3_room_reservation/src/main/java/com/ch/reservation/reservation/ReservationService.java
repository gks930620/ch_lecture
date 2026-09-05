package com.ch.reservation.reservation;

import com.ch.reservation.reservation.dto.CellDTO;
import com.ch.reservation.reservation.dto.ReservationDTO;
import com.ch.reservation.user.UserEntity;
import com.ch.reservation.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 예약 비즈니스 규칙의 중심 — "서버 사이드 검증"이 전부 여기에 모여 있다.
 *
 * 화면(템플릿)에서도 지난 칸의 버튼을 숨기지만, 그것은 사용자 편의일 뿐이다.
 * 화면의 제약은 개발자 도구·curl 등으로 얼마든지 우회할 수 있으므로
 * 진짜 규칙은 반드시 서버(여기)에서 다시 검사한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationService {

    /** 강의실은 A/B/C 3개 고정 (스펙) */
    public static final List<String> ROOMS = List.of("A", "B", "C");

    /** 예약 가능 시간: 09:00~22:00, 1시간 단위 → 시작 시각은 9~21 (13칸) */
    public static final int OPEN_HOUR = 9;
    public static final int LAST_START_HOUR = 21;

    /** 학생 하루 최대 예약 시간 */
    private static final int STUDENT_DAILY_LIMIT = 2;

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    /**
     * 그리드 화면용 데이터 — 키 "강의실-시간"(예: "A-10") → 예약 칸 정보
     * 템플릿에서 grid['A-10'] 이 null이면 빈 칸, 있으면 예약된 칸으로 그린다.
     */
    public Map<String, CellDTO> getGrid(LocalDate date, Long loginUserId) {
        Map<String, CellDTO> grid = new HashMap<>();
        for (ReservationEntity r : reservationRepository.findByDate(date)) {
            boolean mine = loginUserId != null && loginUserId.equals(r.getUser().getId());
            grid.put(r.getRoomName() + "-" + r.getStartHour(),
                    new CellDTO(r.getId(), mask(r.getUser().getNickname()), mine));
        }
        return grid;
    }

    /**
     * 예약 생성 — 서버 검증 4단계
     *
     * @throws IllegalArgumentException 규칙 위반 시 (메시지를 화면에 그대로 표시)
     */
    @Transactional
    public void reserve(Long userId, String roomName, LocalDate date, int startHour) {

        // [검증 1] 강의실·시간 값 자체가 올바른가
        //   화면의 버튼은 A/B/C, 9~21시만 만들어 주지만, 요청 파라미터는 조작될 수 있다.
        if (!ROOMS.contains(roomName)) {
            throw new IllegalArgumentException("존재하지 않는 강의실입니다.");
        }
        if (startHour < OPEN_HOUR || startHour > LAST_START_HOUR) {
            throw new IllegalArgumentException("예약은 09:00~22:00 사이 1시간 단위로만 가능합니다.");
        }

        // [검증 2] 지난 시간 예약 불가
        //   화면에서도 지난 칸은 버튼을 안 그리지만(프론트 차단),
        //   페이지를 열어둔 채 시간이 지나면 버튼이 남는다 → 서버에서 최종 차단.
        LocalDateTime slotStart = date.atTime(startHour, 0);
        if (!slotStart.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("지난 시간은 예약할 수 없습니다.");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        // [검증 3] 학생은 하루 최대 2시간 (관리자는 제한 없음)
        if ("ROLE_STUDENT".equals(user.getRole())
                && reservationRepository.countByUserIdAndDate(userId, date) >= STUDENT_DAILY_LIMIT) {
            throw new IllegalArgumentException("학생은 하루 최대 " + STUDENT_DAILY_LIMIT + "시간까지만 예약할 수 있습니다.");
        }

        // [검증 4-1] 중복 예약 사전 조회 — 대부분의 중복은 여기서 걸러 친절한 메시지를 준다
        if (reservationRepository.existsByRoomNameAndDateAndStartHour(roomName, date, startHour)) {
            throw new IllegalArgumentException("이미 예약된 시간입니다.");
        }

        ReservationEntity reservation = ReservationEntity.builder()
                .roomName(roomName)
                .date(date)
                .startHour(startHour)
                .user(user)
                .build();

        // [검증 4-2] DB 유니크 제약 — 두 사람이 "동시에" 빈 칸을 클릭하면
        //   둘 다 사전 조회를 통과할 수 있다. 그때는 DB가 한 명만 INSERT를 허용한다.
        try {
            reservationRepository.saveAndFlush(reservation);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("이미 예약된 시간입니다. (동시 예약 감지)");
        }
    }

    /** 내 예약 목록 */
    public List<ReservationDTO> getMyReservations(Long userId) {
        return reservationRepository.findByUserIdOrderByDateDescStartHourAsc(userId)
                .stream().map(ReservationDTO::from).toList();
    }

    /**
     * 내 예약 취소 — 본인 것인지 서버에서 확인
     * 화면에는 내 예약만 취소 버튼이 보이지만, id만 바꿔 요청하면 남의 예약도 노려볼 수 있다.
     * → 소유자 검사(서버 차단)가 반드시 필요하다.
     */
    @Transactional
    public void cancelMy(Long userId, Long reservationId) {
        ReservationEntity reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다."));

        if (!reservation.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("본인의 예약만 취소할 수 있습니다.");
        }
        reservationRepository.delete(reservation);
    }

    /** 관리자 — 전체 예약 목록 */
    public List<ReservationDTO> getAllReservations() {
        return reservationRepository.findAllByOrderByDateDescStartHourAsc()
                .stream().map(ReservationDTO::from).toList();
    }

    /** 관리자 — 강제 취소 (소유자 검사 없음, 접근 자체를 ROLE_ADMIN으로 제한) */
    @Transactional
    public void cancelByAdmin(Long reservationId) {
        ReservationEntity reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다."));
        reservationRepository.delete(reservation);
    }

    /** 이름 일부만 표시 — 첫 글자 + 나머지는 * (예: 김학생 → 김**) */
    private String mask(String nickname) {
        if (nickname == null || nickname.length() <= 1) {
            return nickname + "*";
        }
        return nickname.charAt(0) + "*".repeat(nickname.length() - 1);
    }
}
