package com.example.mypage.dto;

import com.example.mypage.entity.MbtiType;

import jakarta.validation.constraints.NotNull;

/**
 * 診断結果を会員プロフィールの MBTI タイプに反映するリクエスト
 */
public record UpdateMbtiRequest(@NotNull MbtiType mbtiType) {
}
