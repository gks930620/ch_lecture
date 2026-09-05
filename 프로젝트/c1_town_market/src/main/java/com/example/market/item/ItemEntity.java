package com.example.market.item;

import com.example.market.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 물품 엔티티 — items 테이블
 *
 * 연관관계: 물품(N) : 판매자(1) — ManyToOne
 */
@Entity
@Table(name = "items")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private Integer price;  // 원 단위

    @Column(nullable = false, length = 2000)
    private String description;

    // enum을 DB에 문자열("DIGITAL")로 저장 — STRING을 안 쓰면 숫자(순서)로 저장되어 위험
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ItemStatus status = ItemStatus.SELLING;

    // 업로드된 사진의 저장 파일명 (없으면 null). 화면에서는 /uploads/{imagePath}로 접근
    private String imagePath;

    // 판매자 — LAZY: 물품 조회 시 판매자는 실제로 사용할 때 조회
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private UserEntity seller;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /** 상태 변경 (판매중 → 예약중 → 판매완료 등) */
    public void changeStatus(ItemStatus status) {
        this.status = status;
    }

    /** 물품 정보 수정 — imagePath는 새 사진을 올린 경우에만 교체 */
    public void update(String title, Integer price, String description, Category category, String imagePath) {
        this.title = title;
        this.price = price;
        this.description = description;
        this.category = category;
        if (imagePath != null) {
            this.imagePath = imagePath;
        }
    }

    /** 이 물품의 판매자인지 확인 (인가 체크용) */
    public boolean isSeller(Long userId) {
        return seller.getId().equals(userId);
    }
}
