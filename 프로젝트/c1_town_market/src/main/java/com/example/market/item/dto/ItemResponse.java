package com.example.market.item.dto;

import com.example.market.item.Category;
import com.example.market.item.ItemEntity;
import com.example.market.item.ItemStatus;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 물품 응답 DTO — 목록·상세 화면에 전달 (Entity 직접 노출 금지)
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemResponse {

    private Long id;
    private String title;
    private Integer price;
    private String description;
    private Category category;
    private ItemStatus status;
    private String imagePath;
    private Long sellerId;
    private String sellerNickname;
    private LocalDateTime createdAt;

    public static ItemResponse from(ItemEntity entity) {
        return ItemResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .price(entity.getPrice())
                .description(entity.getDescription())
                .category(entity.getCategory())
                .status(entity.getStatus())
                .imagePath(entity.getImagePath())
                .sellerId(entity.getSeller().getId())
                .sellerNickname(entity.getSeller().getNickname())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
