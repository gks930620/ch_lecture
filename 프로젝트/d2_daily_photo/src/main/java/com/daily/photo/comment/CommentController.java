package com.daily.photo.comment;

import com.daily.photo.comment.dto.CommentCreateDTO;
import com.daily.photo.comment.dto.CommentDTO;
import com.daily.photo.jwt.model.CustomUserAccount;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // 한 사진의 댓글 목록
    @GetMapping("/photos/{photoId}/comments")
    public ResponseEntity<List<CommentDTO>> getComments(
        @PathVariable Long photoId,
        @AuthenticationPrincipal CustomUserAccount me) {
        return ResponseEntity.ok(commentService.getComments(photoId, me.getId()));
    }

    // 댓글 작성
    @PostMapping("/photos/{photoId}/comments")
    public ResponseEntity<CommentDTO> create(
        @PathVariable Long photoId,
        @RequestBody CommentCreateDTO dto,
        @AuthenticationPrincipal CustomUserAccount me) {
        return ResponseEntity.ok(commentService.create(photoId, me.getId(), dto.getContent()));
    }

    // 댓글 삭제 — 내 댓글만 (남의 댓글이면 서비스가 403을 던진다)
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<?> delete(
        @PathVariable Long commentId,
        @AuthenticationPrincipal CustomUserAccount me) {
        commentService.delete(commentId, me.getId());
        return ResponseEntity.ok(Map.of("message", "삭제되었습니다."));
    }
}
