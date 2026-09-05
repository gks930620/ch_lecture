package com.vote.vote.entity;

import com.vote.security.entity.UserEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vote")
@Getter
@Setter
@NoArgsConstructor
public class VoteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String question;

    // 공유 링크용 짧은 코드 (예: a1b2c3). URL에 긴 id 대신 쓰기 좋고, id를 순서대로 훑는 것도 막아준다.
    @Column(name = "share_code", unique = true, nullable = false, length = 10)
    private String shareCode;

    @Column(nullable = false)
    private boolean closed = false;  // 마감 여부. 마감되면 참여 API를 거절한다.

    @ManyToOne(fetch = FetchType.LAZY)
    private UserEntity owner;  // 만든 사람 (마감 권한 확인용)

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // 투표 저장 시 보기도 함께 저장 (cascade)
    @OneToMany(mappedBy = "vote", cascade = CascadeType.ALL)
    @OrderBy("displayOrder ASC")
    private List<VoteOptionEntity> options = new ArrayList<>();

    public void addOption(VoteOptionEntity option) {
        option.setVote(this);
        options.add(option);
    }
}
