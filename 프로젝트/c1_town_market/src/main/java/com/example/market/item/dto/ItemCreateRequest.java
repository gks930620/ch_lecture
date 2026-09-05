package com.example.market.item.dto;

import com.example.market.item.Category;
import com.example.market.item.ItemEntity;
import com.example.market.user.UserEntity;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 물품 등록/수정 폼 요청 DTO
 *
 * form의 name 속성과 필드명이 일치하면 @ModelAttribute로 자동 바인딩된다.
 * 사진(image)은 multipart/form-data로 함께 전송된다.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemCreateRequest {

    @NotBlank(message = "제목을 입력하세요.")
    private String title;

    @NotNull(message = "가격을 입력하세요.")
    @Min(value = 0, message = "가격은 0원 이상이어야 합니다.")
    private Integer price;

    @NotBlank(message = "설명을 입력하세요.")
    private String description;

    @NotNull(message = "카테고리를 선택하세요.")
    private Category category;

    private MultipartFile image;  // 사진 1장 (선택)

    /**
     * DTO → Entity 변환
     *
     * @param seller     판매자 (Controller에서 로그인 사용자로 조회해 전달)
     * @param imagePath  FileStore가 저장한 파일명 (사진 없으면 null)
     */
    public ItemEntity toEntity(UserEntity seller, String imagePath) {
        return ItemEntity.builder()
                .title(title)
                .price(price)
                .description(description)
                .category(category)
                .imagePath(imagePath)
                .seller(seller)
                .build();
    }
}
