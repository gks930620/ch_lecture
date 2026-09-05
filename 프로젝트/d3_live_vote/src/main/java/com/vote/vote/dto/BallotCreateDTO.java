package com.vote.vote.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BallotCreateDTO {

    @NotNull(message = "보기를 선택하세요.")
    private Long optionId;

    // 브라우저가 localStorage에 저장해 두고 보내는 식별자 (BallotEntity 주석 참고)
    @NotBlank(message = "voterUuid가 필요합니다.")
    @Size(max = 64, message = "voterUuid는 64자 이하여야 합니다.")
    private String voterUuid;
}
