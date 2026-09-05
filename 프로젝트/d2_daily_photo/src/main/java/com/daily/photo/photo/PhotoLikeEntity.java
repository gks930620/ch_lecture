package com.daily.photo.photo;

import com.daily.photo.jwt.entity.UserEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 좋아요 = "누가(user) 어떤 사진(photo)을 눌렀다"는 기록 한 줄.
 * (user_id, photo_id) 유니크 제약으로 "1인 1회"를 DB 차원에서도 보장한다.
 * — 서비스 코드로만 막으면 동시에 두 요청이 들어왔을 때 중복이 생길 수 있는데,
 *   유니크 제약이 있으면 그 경우에도 DB가 두 번째 INSERT를 거부해 준다.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "photo_id"}))
public class PhotoLikeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "photo_id")
    private PhotoEntity photo;
}
