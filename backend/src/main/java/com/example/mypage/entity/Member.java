package com.example.mypage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * 会員（members テーブル）
 */
@Entity
@Table(name = "members")
@Getter
@Setter
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ログイン ID（同じ ID は登録できない） */
    @Column(nullable = false, unique = true)
    private String loginId;

    /** パスワード（BCrypt でハッシュ化した値。平文は保存しない） */
    @Column(nullable = false)
    private String password;

    private String nickname;

    private String email;

    /**
     * MBTI タイプ（16タイプ）。
     * EnumType.STRING を付けると、DB に番号（0, 1, 2...）ではなく
     * "INFP" のような文字列で保存されるため、後から見ても分かりやすい。
     */
    @Enumerated(EnumType.STRING)
    private MbtiType mbtiType;

    /** 自己紹介（最大 200 文字） */
    @Column(length = 200)
    private String bio;
}
