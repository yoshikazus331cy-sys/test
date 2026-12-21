package com.example.mypage.dto;

import com.example.mypage.entity.MbtiType;
import com.example.mypage.entity.Member;

/**
 * 画面に返す会員情報（パスワードは含めない）
 */
public record MemberResponse(
        String loginId,
        String nickname,
        String email,
        MbtiType mbtiType,
        String bio) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(
                member.getLoginId(),
                member.getNickname(),
                member.getEmail(),
                member.getMbtiType(),
                member.getBio());
    }
}
