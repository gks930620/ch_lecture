package com.moyeora.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 회원가입 폼 DTO — 서버 사이드 검증(@Valid) 적용
 *
 * HTML의 required 속성만으로는 부족하다 — 폼을 우회해 직접 요청을 보내면 뚫린다.
 * 그래서 서버에서도 반드시 검증한다. (버튼 숨김 vs 서버 차단과 같은 원리)
 */
@Getter
@Setter
public class SignupForm {

    @NotBlank(message = "아이디를 입력하세요.")
    @Size(min = 3, max = 20, message = "아이디는 3~20자로 입력하세요.")
    private String username;

    @NotBlank(message = "비밀번호를 입력하세요.")
    @Size(min = 4, max = 30, message = "비밀번호는 4자 이상 입력하세요.")
    private String password;

    @NotBlank(message = "닉네임을 입력하세요.")
    @Size(max = 20, message = "닉네임은 20자 이하로 입력하세요.")
    private String nickname;

    // 이메일은 선택 입력 — 값이 없어도 가입할 수 있다
    private String email;
}
