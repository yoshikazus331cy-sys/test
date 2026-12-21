package com.example.mypage.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

/**
 * 診断送信リクエスト（回答一覧）
 */
public record DiagnosisSubmitRequest(
        @NotEmpty @Valid List<DiagnosisAnswerRequest> answers) {
}
