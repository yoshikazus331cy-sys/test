package com.example.mypage.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * 詳しい診断（20問）の結果（diagnosis_results テーブル）
 */
@Entity
@Table(name = "diagnosis_results")
@Getter
@Setter
public class DiagnosisResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DiagnosisMode mode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MbtiType mbtiType;

    /** E 側の割合（0〜100%） */
    @Column(nullable = false)
    private int eiPercent;

    /** S 側の割合（0〜100%） */
    @Column(nullable = false)
    private int snPercent;

    /** T 側の割合（0〜100%） */
    @Column(nullable = false)
    private int tfPercent;

    /** J 側の割合（0〜100%） */
    @Column(nullable = false)
    private int jpPercent;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
