package com.example.market.chat;

import com.example.market.item.ItemEntity;
import com.example.market.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 1:1 채팅방 엔티티 — chat_rooms 테이블
 *
 * 채팅방은 "물품 + 구매희망자" 조합당 하나만 존재한다 (스펙: 같은 두 사람+같은 물품이면 재사용).
 * 판매자는 물품에서 알 수 있지만, 조회 편의를 위해 컬럼으로도 저장한다.
 */
@Entity
@Table(name = "chat_rooms",
        uniqueConstraints = @UniqueConstraint(columnNames = {"item_id", "buyer_id"}))
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRoomEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 거래 대상 물품
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private ItemEntity item;

    // 구매 희망자
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private UserEntity buyer;

    // 판매자
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private UserEntity seller;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /** 이 채팅방의 참여자(구매자 또는 판매자)인지 확인 (인가 체크용) */
    public boolean isParticipant(Long userId) {
        return buyer.getId().equals(userId) || seller.getId().equals(userId);
    }
}
