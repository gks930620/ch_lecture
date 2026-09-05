package com.daily.photo.comment;

import com.daily.photo.comment.dto.CommentDTO;
import com.daily.photo.comment.repository.CommentRepository;
import com.daily.photo.common.exception.BusinessException;
import com.daily.photo.jwt.entity.UserEntity;
import com.daily.photo.jwt.repository.UserRepository;
import com.daily.photo.photo.PhotoEntity;
import com.daily.photo.photo.repository.PhotoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final PhotoRepository photoRepository;
    private final UserRepository userRepository;

    // 한 사진의 댓글 목록 (오래된 순)
    public List<CommentDTO> getComments(Long photoId, Long myUserId) {
        return commentRepository.findByPhotoId(photoId).stream()
            .map(comment -> CommentDTO.from(comment, myUserId))
            .toList();
    }

    @Transactional
    public CommentDTO create(Long photoId, Long myUserId, String content) {
        if (content == null || content.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "댓글 내용을 입력해주세요.");
        }
        if (content.length() > 300) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "댓글은 300자 이내로 입력해주세요.");
        }

        PhotoEntity photo = photoRepository.findById(photoId)
            .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "PHOTO_NOT_FOUND", "존재하지 않는 사진입니다."));
        UserEntity writer = userRepository.findById(myUserId)
            .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "회원 정보를 찾을 수 없습니다."));

        CommentEntity comment = new CommentEntity();
        comment.setPhoto(photo);
        comment.setWriter(writer);
        comment.setContent(content.trim());
        commentRepository.save(comment);

        return CommentDTO.from(comment, myUserId);
    }

    /**
     * 댓글 삭제 — 내 댓글만 가능 (스펙 고정).
     * 프론트가 삭제 버튼을 숨기더라도, 서버가 반드시 다시 검증해야 한다.
     * (URL만 알면 누구나 DELETE 요청을 보낼 수 있기 때문 — 화면에서 숨기는 건 방어가 아니다)
     */
    @Transactional
    public void delete(Long commentId, Long myUserId) {
        CommentEntity comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "COMMENT_NOT_FOUND", "존재하지 않는 댓글입니다."));

        if (!comment.getWriter().getId().equals(myUserId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "FORBIDDEN", "내 댓글만 삭제할 수 있어요.");
        }

        commentRepository.delete(comment);
    }
}
