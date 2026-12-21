package com.example.mypage.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * 1問分の回答（score は -2, -1, 1, 2 のいずれか）
 */
public record DiagnosisAnswerRequest(
        int questionId,
        @Min(-2) @Max(2) int score) {
}
