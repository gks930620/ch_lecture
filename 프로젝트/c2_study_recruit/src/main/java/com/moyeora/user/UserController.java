package com.moyeora.user;

import com.moyeora.user.dto.SignupForm;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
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
    public String signupForm(Model model) {
        model.addAttribute("form", new SignupForm());
        return "signup";
    }

    /**
     * 회원가입 처리
     * @Valid: SignupForm의 @NotBlank, @Size를 서버에서 검증 (실패 내용은 BindingResult에 담김)
     */
    @PostMapping("/signup")
    public String signup(@Valid SignupForm form, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("form", form);
            model.addAttribute("error", bindingResult.getFieldErrors().get(0).getDefaultMessage());
            return "signup";
        }
        try {
            userService.signup(form);
        } catch (IllegalArgumentException e) {
            model.addAttribute("form", form);
            model.addAttribute("error", e.getMessage());
            return "signup";
        }
        return "redirect:/login";
    }
}
