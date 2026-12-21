package com.example.mypage.dto;

/**
 * 画面に返す診断の質問
 */
public record DiagnosisQuestionDto(
        int id,
        String axis,
        String text) {
}
