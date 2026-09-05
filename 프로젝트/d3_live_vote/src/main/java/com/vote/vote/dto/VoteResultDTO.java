package com.vote.vote.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 투표 1건의 현재 상태 + 집계.
 * - GET /api/votes/{key} (새로 접속한 사람의 초기 집계)
 * - /topic/vote/{id} 브로드캐스트 (참여·마감 때마다 최신 집계)
 * - 내 투표 목록
 * 세 곳 모두 이 DTO 하나를 쓴다. REST로 받든 WebSocket으로 받든
 * 프론트는 같은 형식이라 같은 렌더 함수로 그릴 수 있다.
 */
@Getter
@AllArgsConstructor
public class VoteResultDTO {

    private final Long id;
    private final String shareCode;
    private final String question;
    private final boolean closed;
    private final String ownerUsername;
    private final long totalCount;               // 전체 참여 수
    private final List<OptionResult> options;    // 보기별 득표

    @Getter
    @AllArgsConstructor
    public static class OptionResult {
        private final Long id;
        private final String text;
        private final long count;
    }
}
