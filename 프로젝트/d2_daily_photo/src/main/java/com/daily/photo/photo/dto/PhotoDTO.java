package com.daily.photo.photo.dto;

import com.daily.photo.photo.PhotoEntity;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 피드/내 프로필의 사진 카드 한 장.
 * 엔티티(PhotoEntity)에는 없는 화면용 정보(좋아요 수, 내가 눌렀는지, 댓글 수)를 함께 담는다.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhotoDTO {

    private Long id;
    private String writerUsername;
    private String caption;
    private String imagePath;       // <img src>에 그대로 쓰는 웹 경로
    private LocalDateTime createdDate;

    private long likeCount;         // 좋아요 수
    private boolean likedByMe;      // 내가 좋아요를 눌렀는지 (버튼 색칠용)
    private long commentCount;      // 댓글 수
    private boolean mine;           // 내가 올린 사진인지

    // 엔티티 → DTO 변환. 집계값(좋아요 수 등)은 서비스가 한꺼번에 조회해서 넘겨준다.
    public static PhotoDTO from(PhotoEntity photo, long likeCount, boolean likedByMe,
        long commentCount, Long myUserId) {
        return PhotoDTO.builder()
            .id(photo.getId())
            .writerUsername(photo.getWriter().getUsername())
            .caption(photo.getCaption())
            .imagePath(photo.getImagePath())
            .createdDate(photo.getCreatedDate())
            .likeCount(likeCount)
            .likedByMe(likedByMe)
            .commentCount(commentCount)
            .mine(photo.getWriter().getId().equals(myUserId))
            .build();
    }
}
