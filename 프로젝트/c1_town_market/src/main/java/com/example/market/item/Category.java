package com.example.market.item;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 물품 카테고리 — 스펙에 따라 3개 고정
 */
@Getter
@RequiredArgsConstructor
public enum Category {

    DIGITAL("디지털기기"),
    BOOK("도서"),
    LIVING("생활용품");

    private final String displayName;  // 화면 표시용 한글 이름
}
