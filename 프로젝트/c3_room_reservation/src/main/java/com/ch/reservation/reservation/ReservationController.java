package com.ch.reservation.reservation;

import com.ch.reservation.user.CustomUserAccount;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.IntStream;

/**
 * 예약 그리드(홈) / 예약 생성 / 내 예약 목록·취소 Controller
 */
@Controller
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    /**
     * 홈 = 날짜 선택 + 강의실(3) × 시간(13칸) 그리드
     * 비로그인도 볼 수 있다(SecurityConfig에서 "/" permitAll). 예약은 로그인해야 가능.
     *
     * @param date 조회할 날짜 (없으면 오늘)
     */
    @GetMapping("/")
    public String grid(@RequestParam(required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                       @AuthenticationPrincipal CustomUserAccount user,
                       Model model) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        Long loginUserId = (user != null) ? user.getId() : null;

        // 지난 칸 판정: lastPastHour 이하의 시작 시각은 이미 지난 칸
        //   과거 날짜 → 전부(21), 미래 날짜 → 없음(8), 오늘 → 현재 시각까지
        LocalDate today = LocalDate.now();
        int lastPastHour;
        if (targetDate.isBefore(today)) {
            lastPastHour = ReservationService.LAST_START_HOUR;      // 전부 지남
        } else if (targetDate.isAfter(today)) {
            lastPastHour = ReservationService.OPEN_HOUR - 1;        // 아무것도 안 지남
        } else {
            lastPastHour = LocalTime.now().getHour();               // 오늘: 현재 시(時) 칸까지 지남
        }

        model.addAttribute("date", targetDate);
        model.addAttribute("prevDate", targetDate.minusDays(1));
        model.addAttribute("nextDate", targetDate.plusDays(1));
        model.addAttribute("rooms", ReservationService.ROOMS);
        model.addAttribute("hours", hours());                        // [9, 10, ..., 21]
        model.addAttribute("lastPastHour", lastPastHour);
        model.addAttribute("grid", reservationService.getGrid(targetDate, loginUserId));
        model.addAttribute("user", user);
        return "index";
    }

    /** 예약 생성 — 빈 칸의 [예약] 버튼이 POST로 보낸다. 규칙 위반 메시지는 flash로 전달 */
    @PostMapping("/reservations")
    public String reserve(@RequestParam String roomName,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                          @RequestParam int startHour,
                          @AuthenticationPrincipal CustomUserAccount user,
                          RedirectAttributes redirectAttributes) {
        try {
            reservationService.reserve(user.getId(), roomName, date, startHour);
            redirectAttributes.addFlashAttribute("message",
                    date + " " + startHour + ":00 " + roomName + " 강의실 예약이 완료되었습니다.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/?date=" + date;
    }

    /** 내 예약 목록 */
    @GetMapping("/my")
    public String myReservations(@AuthenticationPrincipal CustomUserAccount user, Model model) {
        model.addAttribute("reservations", reservationService.getMyReservations(user.getId()));
        model.addAttribute("user", user);
        return "my";
    }

    /** 내 예약 취소 — 본인 확인은 Service에서 (서버 차단) */
    @PostMapping("/reservations/{id}/cancel")
    public String cancel(@PathVariable Long id,
                         @AuthenticationPrincipal CustomUserAccount user,
                         RedirectAttributes redirectAttributes) {
        try {
            reservationService.cancelMy(user.getId(), id);
            redirectAttributes.addFlashAttribute("message", "예약이 취소되었습니다.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/my";
    }

    /** 시작 시각 목록 [9, 10, ..., 21] — 13칸 */
    private List<Integer> hours() {
        return IntStream.rangeClosed(ReservationService.OPEN_HOUR, ReservationService.LAST_START_HOUR)
                .boxed().toList();
    }
}
