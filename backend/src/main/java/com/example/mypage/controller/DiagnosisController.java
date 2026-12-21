package com.example.mypage.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.mypage.dto.DiagnosisQuestionDto;
import com.example.mypage.dto.DiagnosisResultResponse;
import com.example.mypage.dto.DiagnosisSubmitRequest;
import com.example.mypage.entity.DiagnosisMode;
import com.example.mypage.service.DiagnosisService;

import jakarta.validation.Valid;

/**
 * 性格診断 API。
 * かんたん診断（12問）は未ログインでも利用可、詳しい診断（20問）と履歴操作はログイン必須。
 */
@RestController
@RequestMapping("/api/diagnosis")
public class DiagnosisController {

    private final DiagnosisService diagnosisService;

    public DiagnosisController(DiagnosisService diagnosisService) {
        this.diagnosisService = diagnosisService;
    }

    @GetMapping("/simple/questions")
    public List<DiagnosisQuestionDto> getSimpleQuestions() {
        return diagnosisService.getQuestions(DiagnosisMode.SIMPLE);
    }

    @PostMapping("/simple")
    public DiagnosisResultResponse submitSimple(@Valid @RequestBody DiagnosisSubmitRequest request) {
        return diagnosisService.diagnoseSimple(request.answers());
    }

    @GetMapping("/detail/questions")
    public List<DiagnosisQuestionDto> getDetailQuestions() {
        return diagnosisService.getQuestions(DiagnosisMode.DETAIL);
    }

    @PostMapping("/detail")
    public DiagnosisResultResponse submitDetail(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody DiagnosisSubmitRequest request) {
        return diagnosisService.diagnoseDetail(user.getUsername(), request.answers());
    }

    @GetMapping("/history")
    public List<DiagnosisResultResponse> getHistory(@AuthenticationPrincipal UserDetails user) {
        return diagnosisService.getHistory(user.getUsername());
    }

    @DeleteMapping("/history/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHistory(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        diagnosisService.deleteHistory(user.getUsername(), id);
    }
}
