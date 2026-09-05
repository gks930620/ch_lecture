package com.example.market.item;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 물품 상태 — 스펙에 따라 3단계 고정 (판매중 → 예약중 → 판매완료)
 */
@Getter
@RequiredArgsConstructor
public enum ItemStatus {

    SELLING("판매중"),
    RESERVED("예약중"),
    SOLD("판매완료");

    private final String displayName;  // 화면 표시용 한글 이름
}
