package com.vote.vote.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VoteCreateDTO {

    @NotBlank(message = "질문을 입력하세요.")
    @Size(max = 100, message = "질문은 100자 이하로 입력하세요.")
    private String question;

    // 스펙: 보기 2~5개 (객관식 단일 선택)
    @Size(min = 2, max = 5, message = "보기는 2개 이상 5개 이하여야 합니다.")
    private List<@NotBlank(message = "빈 보기는 만들 수 없습니다.")
                 @Size(max = 100, message = "보기는 100자 이하로 입력하세요.") String> options;
}
