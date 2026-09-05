package com.daily.photo.common.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.data.domain.Slice;

/**
 * 무한 스크롤용 페이징 응답.
 * 무한 스크롤은 "전체 몇 페이지인지"가 필요 없고 "다음 페이지가 있는지(hasNext)"만 있으면 된다.
 * 그래서 전체 개수(count 쿼리)까지 세는 Page 대신 Slice 를 쓴다 — count 쿼리 한 번이 절약된다.
 */
@Getter
@AllArgsConstructor
public class PageResponse<T> {
    private List<T> content;  // 이번 페이지 데이터
    private int page;         // 현재 페이지 번호 (0부터)
    private int size;         // 페이지 크기 (피드는 10 고정)
    private boolean hasNext;  // 다음 페이지 존재 여부 → 프론트가 이 값으로 스크롤 계속 여부 판단

    public static <T, E> PageResponse<T> of(Slice<E> slice, List<T> content) {
        return new PageResponse<>(content, slice.getNumber(), slice.getSize(), slice.hasNext());
    }
}
