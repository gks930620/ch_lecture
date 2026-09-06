package com.shop.goods.jwt.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JoinDTO {

    @NotBlank(message = "아이디를 입력해 주세요.")
    @Size(min = 3, max = 20, message = "아이디는 3~20자로 입력해 주세요.")
    // 아이디에 <, > 같은 문자를 허용하면 화면에 표시할 때 스크립트 주입(XSS) 재료가 된다 → 영문/숫자만
    @Pattern(regexp = "^[a-zA-Z0-9]{3,20}$", message = "아이디는 영문과 숫자만 사용할 수 있어요.")
    private String username;

    @NotBlank(message = "비밀번호를 입력해 주세요.")
    @Size(min = 4, max = 30, message = "비밀번호는 4~30자로 입력해 주세요.")
    private String password;
}
