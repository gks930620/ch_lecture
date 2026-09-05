package com.vote.vote.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 한 표(투표 참여 1건).
 *
 * [1인 1표 — 비로그인 사용자 식별 전략]
 * 참여는 비로그인도 가능하므로 회원 id로는 식별할 수 없다.
 * 대신 브라우저가 처음 접속할 때 스스로 uuid를 만들어 localStorage에 저장해 두고,
 * 참여할 때마다 그 uuid를 함께 보낸다. 서버는 (투표 id, uuid) 유니크 제약으로 중복을 거절한다.
 *
 * ※ 완벽한 중복 방지는 불가능하다.
 *   localStorage를 지우거나, 시크릿 창/다른 브라우저를 쓰면 uuid가 새로 만들어져 또 투표할 수 있다.
 *   "브라우저당 1회" 수준의 가벼운 방지책이며, 엄격하게 막으려면 결국 로그인(회원 id 기준)이 필요하다.
 *   이 한계 자체가 D-3 주제의 배움 포인트다. (README 참고)
 */
@Entity
@Table(name = "ballot",
    uniqueConstraints = @UniqueConstraint(columnNames = {"vote_id", "voter_uuid"}))
@Getter
@Setter
@NoArgsConstructor
public class BallotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private VoteEntity vote;

    @ManyToOne(fetch = FetchType.LAZY)
    private VoteOptionEntity option;  // 어느 보기에 투표했나

    @Column(name = "voter_uuid", nullable = false, length = 64)
    private String voterUuid;  // 브라우저(클라이언트)가 만들어 보내는 식별자

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
