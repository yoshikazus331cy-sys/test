package com.example.mypage.dto;

import java.time.LocalDateTime;

import com.example.mypage.entity.DiagnosisMode;
import com.example.mypage.entity.DiagnosisResult;
import com.example.mypage.entity.MbtiType;

/**
 * 診断結果のレスポンス
 */
public record DiagnosisResultResponse(
        Long id,
        DiagnosisMode mode,
        MbtiType mbtiType,
        int eiPercent,
        int snPercent,
        int tfPercent,
        int jpPercent,
        LocalDateTime createdAt) {

    public static DiagnosisResultResponse from(DiagnosisResult result) {
        return new DiagnosisResultResponse(
                result.getId(),
                result.getMode(),
                result.getMbtiType(),
                result.getEiPercent(),
                result.getSnPercent(),
                result.getTfPercent(),
                result.getJpPercent(),
                result.getCreatedAt());
    }
}
