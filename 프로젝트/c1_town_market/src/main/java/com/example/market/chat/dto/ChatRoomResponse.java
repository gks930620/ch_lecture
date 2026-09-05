package com.example.market.chat.dto;

import com.example.market.chat.ChatRoomEntity;
import lombok.*;

/**
 * 채팅방 응답 DTO — 채팅방 목록·입장 화면용
 *
 * otherNickname: 현재 사용자 기준의 상대방 닉네임
 *   (내가 구매자면 판매자, 내가 판매자면 구매자)
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRoomResponse {

    private Long id;
    private Long itemId;
    private String itemTitle;
    private Integer itemPrice;
    private String itemStatusName;  // 물품 상태 한글명 (판매중/예약중/판매완료)
    private String otherNickname;

    public static ChatRoomResponse of(ChatRoomEntity entity, Long currentUserId) {
        boolean iAmBuyer = entity.getBuyer().getId().equals(currentUserId);
        return ChatRoomResponse.builder()
                .id(entity.getId())
                .itemId(entity.getItem().getId())
                .itemTitle(entity.getItem().getTitle())
                .itemPrice(entity.getItem().getPrice())
                .itemStatusName(entity.getItem().getStatus().getDisplayName())
                .otherNickname(iAmBuyer
                        ? entity.getSeller().getNickname()
                        : entity.getBuyer().getNickname())
                .build();
    }
}
