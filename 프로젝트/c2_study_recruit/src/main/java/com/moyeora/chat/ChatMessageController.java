package com.moyeora.chat;

import com.moyeora.chat.dto.ChatMessageDTO;
import com.moyeora.study.StudyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import com.moyeora.user.CustomUserAccount;
import java.security.Principal;

/**
 * STOMP 메시지 컨트롤러 — 채팅 메시지 수신 및 브로드캐스트
 *
 * 클라이언트 → /pub/study/message (SEND)
 * 서버 → /sub/study/{studyId} (해당 채팅방 구독자 전원에게 브로드캐스트)
 *
 * ★ "승인된 참여자만 입장"을 서버에서 막는 지점 (2/3):
 *   SockJS 핸드셰이크는 로그인 세션을 그대로 쓰므로, STOMP 메시지에도 Principal(로그인 정보)이 붙는다.
 *   페이지 진입 검증(1/2)만 하면 개발자 도구로 직접 STOMP 프레임을 보내는 것까지는 못 막으므로,
 *   메시지 전송 시점에도 스터디 멤버인지 확인하고 아니면 버린다.
 *   (3/3은 StompSecurityInterceptor — 구독 시점 검증. 전송만 막으면 대화를 엿보는 것은 못 막는다)
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatMessageController {

    private final SimpMessageSendingOperations messageSendingOperations;
    private final StudyService studyService;

    @MessageMapping("/study/message")
    public void message(ChatMessageDTO message, Principal principal) {
        // 서버 검증: 로그인 세션이 없거나 스터디 멤버가 아니면 메시지를 무시한다
        if (principal == null || !studyService.isChatMember(message.getStudyId(), principal.getName())) {
            log.warn("채팅 권한 없는 메시지 차단: studyId={}, principal={}",
                    message.getStudyId(), principal != null ? principal.getName() : null);
            return;
        }

        // 발신자는 서버가 정한다 — 클라이언트가 보낸 sender를 그대로 쓰면 남의 이름으로 말할 수 있다
        CustomUserAccount user = (CustomUserAccount) ((Authentication) principal).getPrincipal();
        message.setSender(user.getNickname());

        if (ChatMessageDTO.MessageType.ENTER.equals(message.getType())) {
            message.setMessage(message.getSender() + "님이 입장했습니다.");
        } else if (ChatMessageDTO.MessageType.LEAVE.equals(message.getType())) {
            message.setMessage(message.getSender() + "님이 퇴장했습니다.");
        }

        messageSendingOperations.convertAndSend(
                "/sub/study/" + message.getStudyId(),
                message
        );
    }
}
