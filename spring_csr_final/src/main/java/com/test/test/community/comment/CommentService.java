package com.test.test.community.comment;

import com.test.test.common.exception.AccessDeniedException;
import com.test.test.common.exception.EntityNotFoundException;
import com.test.test.community.CommunityEntity;
import com.test.test.community.comment.dto.CommentCreateDTO;
import com.test.test.community.comment.dto.CommentDTO;
import com.test.test.community.comment.dto.CommentUpdateDTO;
import com.test.test.community.comment.repository.CommentRepository;
import com.test.test.community.repository.CommunityRepository;
import com.test.test.jwt.entity.UserEntity;
import com.test.test.jwt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final CommunityRepository communityRepository;
    private final UserRepository userRepository;

    public Page<CommentDTO> getCommentsByCommunityId(Long communityId, Pageable pageable) {
        return commentRepository.findByCommunityIdWithUser(communityId, pageable)
                .map(CommentDTO::from);
    }

    /**
     * 댓글 단건 조회 — 생성 API의 Location 헤더(/api/comments/{id})가 가리키는 조회
     */
    public CommentDTO getComment(Long commentId) {
        return commentRepository.findByIdWithUser(commentId)
                .map(CommentDTO::from)
                .orElseThrow(() -> EntityNotFoundException.of("Comment", commentId));
    }

    @Transactional
    public CommentDTO createComment(Long communityId, CommentCreateDTO createDTO, String username) {
        CommunityEntity community = communityRepository.findByIdAndIsDeletedFalse(communityId)
                .orElseThrow(() -> EntityNotFoundException.of("Community", communityId));

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> EntityNotFoundException.of("User", username));

        CommentEntity comment = createDTO.toEntity(community, user);
        return CommentDTO.from(commentRepository.save(comment));
    }

    @Transactional
    public CommentDTO updateComment(Long commentId, CommentUpdateDTO updateDTO, String username) {
        CommentEntity comment = findActiveComment(commentId);
        if (!comment.isWrittenBy(username)) {
            throw AccessDeniedException.forUpdate("Comment");
        }
        comment.update(updateDTO.getContent());
        return CommentDTO.from(comment);
    }

    @Transactional
    public void deleteComment(Long commentId, String username) {
        CommentEntity comment = findActiveComment(commentId);
        if (!comment.isWrittenBy(username)) {
            throw AccessDeniedException.forDelete("Comment");
        }
        comment.softDelete();
    }

    /** 삭제되지 않은 댓글 조회 — 이미 삭제한 댓글은 없는 것으로 취급한다 (404) */
    private CommentEntity findActiveComment(Long commentId) {
        return commentRepository.findById(commentId)
                .filter(comment -> !comment.getIsDeleted())
                .orElseThrow(() -> EntityNotFoundException.of("Comment", commentId));
    }
}
