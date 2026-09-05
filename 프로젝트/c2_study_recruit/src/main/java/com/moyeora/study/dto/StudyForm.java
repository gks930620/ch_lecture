package com.moyeora.study.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 모집글 작성/수정 폼 DTO — Validation 담당
 *
 * 스펙의 필수 항목(주제/정원 2~10/모집 마감일)을 어노테이션으로 검증한다.
 * Controller에서 @Valid와 함께 사용 → 실패하면 BindingResult에 담겨 폼으로 되돌아간다.
 */
@Getter
@Setter               // 폼 바인딩(th:field)에는 setter가 필요하다
@NoArgsConstructor
public class StudyForm {

    @NotBlank(message = "스터디 주제를 입력하세요.")
    @Size(max = 100, message = "주제는 100자 이내로 입력하세요.")
    private String title;

    @NotBlank(message = "스터디 소개를 입력하세요.")
    @Size(max = 2000, message = "소개는 2000자 이내로 입력하세요.")
    private String description;

    @NotNull(message = "정원을 입력하세요.")
    @Min(value = 2, message = "정원은 최소 2명입니다.")
    @Max(value = 10, message = "정원은 최대 10명입니다.")
    private Integer capacity;

    @NotNull(message = "모집 마감일을 선택하세요.")
    @FutureOrPresent(message = "모집 마감일은 오늘 이후 날짜여야 합니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)   // <input type="date">의 "yyyy-MM-dd" 바인딩
    private LocalDate deadline;
}
