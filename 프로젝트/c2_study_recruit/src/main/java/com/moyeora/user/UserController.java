package com.moyeora.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * 로그인/회원가입 컨트롤러
 *
 * ※ POST /loginProc(로그인 처리)과 POST /logout(로그아웃)은
 *   Spring Security가 가로채서 처리하므로 Controller 메서드가 없다.
 */
@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** 로그인 폼 — 실패 시 Security가 /login?error=true 로 리다이렉트한다 */
    @GetMapping("/login")
    public String loginForm(@RequestParam(required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("error", "아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        return "login";
    }

    /** 회원가입 폼 */
    @GetMapping("/signup")
    public String signupForm() {
        return "signup";
    }

    /** 회원가입 처리 */
    @PostMapping("/signup")
    public String signup(@RequestParam String username,
                         @RequestParam String password,
                         @RequestParam String nickname,
                         @RequestParam(required = false) String email,
                         Model model) {
        try {
            userService.signup(username, password, email, nickname);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "signup";
        }
        return "redirect:/login";
    }
}
