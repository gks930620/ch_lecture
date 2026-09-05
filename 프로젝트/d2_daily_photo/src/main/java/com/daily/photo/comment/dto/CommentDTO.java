package com.daily.photo.comment.dto;

import com.daily.photo.comment.CommentEntity;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentDTO {

    private Long id;
    private String writerUsername;
    private String content;
    private LocalDateTime createdDate;
    private boolean mine;   // 내 댓글인지 — 프론트가 이 값으로 삭제 버튼을 보여줄지 정한다
                            // (버튼을 숨겨도 서버가 다시 검증한다. 프론트만 믿으면 안 됨)

    public static CommentDTO from(CommentEntity comment, Long myUserId) {
        return CommentDTO.builder()
            .id(comment.getId())
            .writerUsername(comment.getWriter().getUsername())
            .content(comment.getContent())
            .createdDate(comment.getCreatedDate())
            .mine(comment.getWriter().getId().equals(myUserId))
            .build();
    }
}
