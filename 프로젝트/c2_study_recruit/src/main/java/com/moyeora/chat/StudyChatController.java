package com.moyeora.chat;

import com.moyeora.study.StudyService;
import com.moyeora.study.dto.StudyDetailResponse;
import com.moyeora.user.CustomUserAccount;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 스터디 채팅방 페이지 컨트롤러
 *
 * ★ "승인된 참여자만 입장"을 서버에서 막는 지점 (1/3):
 *   화면에서 채팅 버튼을 숨기는 것만으로는 URL 직접 입력으로 뚫린다.
 *   그래서 페이지 진입 시점에 서버에서 자격(모임장 or 승인된 참여자)을 검증한다.
 *   (2/3은 ChatMessageController — 메시지 전송 시점 검증, 3/3은 StompSecurityInterceptor — 구독 시점 검증)
 */
@Controller
@RequiredArgsConstructor
public class StudyChatController {

    private final StudyService studyService;

    /** 스터디 채팅방 입장 — 모임장 또는 승인된 참여자만 */
    @GetMapping("/studies/{studyId}/chat")
    public String chatRoom(@PathVariable Long studyId,
                           @AuthenticationPrincipal CustomUserAccount user,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        // 서버 검증: 자격이 없으면 상세 페이지로 돌려보낸다
        if (!studyService.isChatMember(studyId, user.getUsername())) {
            redirectAttributes.addFlashAttribute("errorMessage", "채팅방은 모임장과 승인된 참여자만 입장할 수 있습니다.");
            return "redirect:/studies/" + studyId;
        }

        StudyDetailResponse study = studyService.getStudy(studyId, user.getId());
        model.addAttribute("study", study);
        model.addAttribute("user", user);
        return "chat/room";
    }
}
