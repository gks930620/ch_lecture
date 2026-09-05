package com.daily.photo.photo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 좋아요 토글 결과 — 프론트가 서버 확정값으로 버튼 상태와 숫자를 다시 그린다.
 * (프론트에서 +1/-1로 계산하지 않는 이유: 다른 사람 좋아요와 어긋날 수 있어서 서버 값이 기준)
 */
@Getter
@AllArgsConstructor
public class LikeResultDTO {
    private boolean liked;    // 토글 후 상태: true=좋아요 됨, false=취소됨
    private long likeCount;   // 토글 후 이 사진의 전체 좋아요 수
}
