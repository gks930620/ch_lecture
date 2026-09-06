package com.moyeora.study;

import com.moyeora.study.dto.StudyForm;
import com.moyeora.user.CustomUserAccount;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 스터디 모집 SSR 컨트롤러
 *
 * 원칙:
 *   - Controller는 요청/응답 처리만. 규칙 검증은 전부 Service에서.
 *   - Service가 던진 예외(IllegalArgumentException/IllegalStateException)는
 *     flash 메시지("errorMessage")로 바꿔 화면에 보여준다.
 */
@Controller
@RequiredArgsConstructor
public class StudyController {

    private final StudyService studyService;

    // ─────────────────── 목록 / 상세 ───────────────────

    /** 모집글 목록 — 비로그인도 조회 가능 */
    @GetMapping("/studies")
    public String list(@AuthenticationPrincipal CustomUserAccount user, Model model) {
        model.addAttribute("studies", studyService.getStudies());
        model.addAttribute("user", user);   // 비로그인이면 null
        return "study/list";
    }

    /** 모집글 상세 — 비로그인도 조회 가능 (신청 버튼은 상태에 따라 달라짐) */
    @GetMapping("/studies/{studyId}")
    public String detail(@PathVariable Long studyId,
                         @AuthenticationPrincipal CustomUserAccount user,
                         Model model) {
        Long loginUserId = (user != null) ? user.getId() : null;
        model.addAttribute("study", studyService.getStudy(studyId, loginUserId));
        model.addAttribute("user", user);
        return "study/detail";
    }

    // ─────────────────── 작성 / 수정 / 삭제 ───────────────────

    /** 작성 폼 */
    @GetMapping("/studies/new")
    public String createForm(Model model) {
        model.addAttribute("studyForm", new StudyForm());
        model.addAttribute("mode", "create");
        return "study/form";
    }

    /**
     * 작성 처리 — @Valid로 StudyForm 검증
     * 검증 실패 시 BindingResult에 에러가 담기고, 폼 화면을 다시 보여준다 (th:errors로 표시)
     */
    @PostMapping("/studies")
    public String create(@Valid @ModelAttribute StudyForm studyForm,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal CustomUserAccount user,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("mode", "create");
            return "study/form";
        }
        Long studyId = studyService.create(studyForm, user.getId());
        return "redirect:/studies/" + studyId;
    }

    /** 수정 폼 — 모임장만 (Service에서 검증) */
    @GetMapping("/studies/{studyId}/edit")
    public String editForm(@PathVariable Long studyId,
                           @AuthenticationPrincipal CustomUserAccount user,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("studyForm", studyService.getFormForEdit(studyId, user.getId()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/studies/" + studyId;
        }
        model.addAttribute("mode", "edit");
        model.addAttribute("studyId", studyId);
        return "study/form";
    }

    /** 수정 처리 */
    @PostMapping("/studies/{studyId}/edit")
    public String edit(@PathVariable Long studyId,
                       @Valid @ModelAttribute StudyForm studyForm,
                       BindingResult bindingResult,
                       @AuthenticationPrincipal CustomUserAccount user,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("mode", "edit");
            model.addAttribute("studyId", studyId);
            return "study/form";
        }
        try {
            studyService.update(studyId, studyForm, user.getId());
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/studies/" + studyId;
    }

    /** 삭제 처리 — 모임장만 */
    @PostMapping("/studies/{studyId}/delete")
    public String delete(@PathVariable Long studyId,
                         @AuthenticationPrincipal CustomUserAccount user,
                         RedirectAttributes redirectAttributes) {
        try {
            studyService.delete(studyId, user.getId());
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/studies/" + studyId;
        }
        return "redirect:/studies";
    }

    // ─────────────────── 신청 / 승인 / 거절 ───────────────────

    /** 스터디 신청 — 규칙 위반(모임장 본인, 마감, 정원, 중복)은 Service가 예외로 알려준다 */
    @PostMapping("/studies/{studyId}/apply")
    public String apply(@PathVariable Long studyId,
                        @AuthenticationPrincipal CustomUserAccount user,
                        RedirectAttributes redirectAttributes) {
        try {
            studyService.apply(studyId, user.getId());
            redirectAttributes.addFlashAttribute("successMessage", "신청이 완료되었습니다. 모임장의 승인을 기다려주세요.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/studies/" + studyId;
    }

    /** 신청자 관리 화면 — 모임장 전용 */
    @GetMapping("/studies/{studyId}/applicants")
    public String applicants(@PathVariable Long studyId,
                             @AuthenticationPrincipal CustomUserAccount user,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("applicants", studyService.getApplicants(studyId, user.getId()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/studies/" + studyId;
        }
        model.addAttribute("study", studyService.getStudy(studyId, user.getId()));
        model.addAttribute("user", user);
        return "study/applicants";
    }

    /** 신청 승인 — 승인 시점에 정원을 다시 확인한다 (Service 주석 참고) */
    @PostMapping("/applications/{applicationId}/approve")
    public String approve(@PathVariable Long applicationId,
                          @AuthenticationPrincipal CustomUserAccount user,
                          RedirectAttributes redirectAttributes) {
        Long studyId = null;
        try {
            // 사전 조회도 try 안에서 — 없는 applicationId면 여기서 예외가 나므로 500이 아니라 flash로 처리
            studyId = studyService.getStudyIdOfApplication(applicationId);
            studyService.approve(applicationId, user.getId());
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            if (studyId == null) {   // 신청 자체를 못 찾은 경우 — 돌아갈 스터디가 없으니 내 스터디로
                return "redirect:/my-studies";
            }
        }
        return "redirect:/studies/" + studyId + "/applicants";
    }

    /** 신청 거절 */
    @PostMapping("/applications/{applicationId}/reject")
    public String reject(@PathVariable Long applicationId,
                         @AuthenticationPrincipal CustomUserAccount user,
                         RedirectAttributes redirectAttributes) {
        Long studyId = null;
        try {
            // 사전 조회도 try 안에서 — 없는 applicationId면 여기서 예외가 나므로 500이 아니라 flash로 처리
            studyId = studyService.getStudyIdOfApplication(applicationId);
            studyService.reject(applicationId, user.getId());
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            if (studyId == null) {   // 신청 자체를 못 찾은 경우 — 돌아갈 스터디가 없으니 내 스터디로
                return "redirect:/my-studies";
            }
        }
        return "redirect:/studies/" + studyId + "/applicants";
    }

    // ─────────────────── 내 스터디 ───────────────────

    /** 내 스터디 목록 — 모임장으로 만든 것 / 참여자로 신청한 것 구분 표시 */
    @GetMapping("/my-studies")
    public String myStudies(@AuthenticationPrincipal CustomUserAccount user, Model model) {
        model.addAttribute("ownedStudies", studyService.getMyOwnedStudies(user.getId()));
        model.addAttribute("appliedStudies", studyService.getMyAppliedStudies(user.getId()));
        model.addAttribute("user", user);
        return "study/my";
    }
}
