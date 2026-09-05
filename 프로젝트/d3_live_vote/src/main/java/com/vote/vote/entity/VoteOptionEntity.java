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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vote_option",
    // 같은 투표 안에서 보기 순번(1~5)은 중복될 수 없다. data.sql의 MERGE KEY로도 쓰인다.
    uniqueConstraints = @UniqueConstraint(columnNames = {"vote_id", "display_order"}))
@Getter
@Setter
@NoArgsConstructor
public class VoteOptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private VoteEntity vote;

    @Column(nullable = false, length = 100)
    private String text;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;  // 보기 순서 (1부터)
}
