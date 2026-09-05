package com.example.market.item;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 물품 Repository — Spring Data JPA 쿼리 메서드로 검색·필터 처리
 */
public interface ItemRepository extends JpaRepository<ItemEntity, Long> {

    // 제목 검색 + 페이징: WHERE title LIKE %키워드%
    // 키워드가 빈 문자열("")이면 전체가 매칭되므로 "검색 없음"도 이 메서드 하나로 처리 가능
    Page<ItemEntity> findByTitleContaining(String keyword, Pageable pageable);

    // 카테고리 필터 + 제목 검색 + 페이징
    Page<ItemEntity> findByCategoryAndTitleContaining(Category category, String keyword, Pageable pageable);

    // 내 판매 물품 (최신순)
    List<ItemEntity> findBySellerIdOrderByIdDesc(Long sellerId);
}
