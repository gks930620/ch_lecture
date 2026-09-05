package com.ch.reservation.admin;

import com.ch.reservation.reservation.ReservationService;
import com.ch.reservation.user.CustomUserAccount;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 관리자 화면 — 전체 예약 조회 + 강제 취소
 *
 * 이중 보호 (버튼 숨김만으로는 부족하다):
 *   0) 화면: 관리자 메뉴 링크는 ROLE_ADMIN일 때만 보인다 (sec:authorize) — 단순 편의
 *   1) URL 보호: SecurityConfig에서 /admin/** → hasRole("ADMIN")
 *   2) 메서드 보호: 아래 @PreAuthorize — URL 규칙이 실수로 지워져도 여기서 한 번 더 막는다
 * 학생이 주소창에 /admin을 직접 쳐도 403 Forbidden.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")   // 이 컨트롤러의 모든 메서드는 ROLE_ADMIN만 실행 가능
public class AdminController {

    private final ReservationService reservationService;

    /** 전체 예약 목록 */
    @GetMapping
    public String adminPage(@AuthenticationPrincipal CustomUserAccount user, Model model) {
        model.addAttribute("reservations", reservationService.getAllReservations());
        model.addAttribute("user", user);
        return "admin";
    }

    /** 강제 취소 — 누구의 예약이든 삭제 가능 (관리자 권한) */
    @PostMapping("/reservations/{id}/cancel")
    public String forceCancel(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reservationService.cancelByAdmin(id);
            redirectAttributes.addFlashAttribute("message", "예약을 강제 취소했습니다.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }
}
