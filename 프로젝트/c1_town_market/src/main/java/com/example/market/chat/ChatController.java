package com.example.market.chat;

import com.example.market.user.CustomUserAccount;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * 채팅 SSR 컨트롤러 (SecurityConfig에서 /chat/** 는 로그인 필수)
 *
 * POST /chat/items/{itemId}  → 물품 상세의 "채팅하기" — 기존 방 재사용 또는 생성 후 입장
 * GET  /chat/rooms           → 내 채팅방 목록
 * GET  /chat/rooms/{roomId}  → 채팅방 입장 (이전 대화 + STOMP 실시간)
 */
@Controller
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    /** 물품 상세에서 "판매자와 채팅하기" 클릭 */
    @PostMapping("/items/{itemId}")
    public String startChat(@PathVariable Long itemId,
                            @AuthenticationPrincipal CustomUserAccount user) {
        Long roomId = chatService.getOrCreateRoom(itemId, user.getId());
        return "redirect:/chat/rooms/" + roomId;
    }

    /** 내 채팅방 목록 */
    @GetMapping("/rooms")
    public String rooms(@AuthenticationPrincipal CustomUserAccount user, Model model) {
        model.addAttribute("rooms", chatService.getMyRooms(user.getId()));
        model.addAttribute("user", user);
        return "chat/rooms";
    }

    /** 채팅방 입장 */
    @GetMapping("/rooms/{roomId}")
    public String enterRoom(@PathVariable Long roomId,
                            @AuthenticationPrincipal CustomUserAccount user,
                            Model model) {
        model.addAttribute("room", chatService.getRoom(roomId, user.getId()));
        model.addAttribute("messages", chatService.getMessages(roomId));
        model.addAttribute("user", user);
        return "chat/room";
    }
}
