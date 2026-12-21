package com.example.mypage.service;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.mypage.dto.DiagnosisAnswerRequest;
import com.example.mypage.dto.DiagnosisQuestionDto;
import com.example.mypage.dto.DiagnosisResultResponse;
import com.example.mypage.entity.DiagnosisMode;
import com.example.mypage.entity.DiagnosisResult;
import com.example.mypage.entity.MbtiType;
import com.example.mypage.entity.Member;
import com.example.mypage.repository.DiagnosisResultRepository;
import com.example.mypage.repository.MemberRepository;
import com.example.mypage.service.DiagnosisQuestionBank.Axis;
import com.example.mypage.service.DiagnosisQuestionBank.Question;

/**
 * 性格診断の質問取得・結果判定・履歴管理を行う。
 */
@Service
public class DiagnosisService {

    private final DiagnosisResultRepository diagnosisResultRepository;
    private final MemberRepository memberRepository;

    public DiagnosisService(
            DiagnosisResultRepository diagnosisResultRepository,
            MemberRepository memberRepository) {
        this.diagnosisResultRepository = diagnosisResultRepository;
        this.memberRepository = memberRepository;
    }

    public List<DiagnosisQuestionDto> getQuestions(DiagnosisMode mode) {
        return DiagnosisQuestionBank.getQuestions(mode).stream()
                .map(Question::toDto)
                .toList();
    }

    /**
     * 未ログインでも利用できるかんたん診断（12問）。DB には保存せず結果だけ返す。
     */
    public DiagnosisResultResponse diagnoseSimple(List<DiagnosisAnswerRequest> answers) {
        ComputedResult computed = evaluate(DiagnosisMode.SIMPLE, answers);
        return new DiagnosisResultResponse(
                null,
                DiagnosisMode.SIMPLE,
                computed.mbtiType(),
                computed.eiPercent(),
                computed.snPercent(),
                computed.tfPercent(),
                computed.jpPercent(),
                null);
    }

    /**
     * ログイン会員向けの詳しい診断（20問）。結果を DB に保存して返す。
     */
    @Transactional
    public DiagnosisResultResponse diagnoseDetail(String loginId, List<DiagnosisAnswerRequest> answers) {
        Member member = findMemberOrThrow(loginId);
        ComputedResult computed = evaluate(DiagnosisMode.DETAIL, answers);

        DiagnosisResult entity = new DiagnosisResult();
        entity.setMember(member);
        entity.setMode(DiagnosisMode.DETAIL);
        entity.setMbtiType(computed.mbtiType());
        entity.setEiPercent(computed.eiPercent());
        entity.setSnPercent(computed.snPercent());
        entity.setTfPercent(computed.tfPercent());
        entity.setJpPercent(computed.jpPercent());
        entity.setCreatedAt(LocalDateTime.now());

        DiagnosisResult saved = diagnosisResultRepository.save(entity);
        return DiagnosisResultResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<DiagnosisResultResponse> getHistory(String loginId) {
        Member member = findMemberOrThrow(loginId);
        return diagnosisResultRepository.findByMemberOrderByCreatedAtDescIdDesc(member).stream()
                .map(DiagnosisResultResponse::from)
                .toList();
    }

    @Transactional
    public void deleteHistory(String loginId, Long id) {
        Member member = findMemberOrThrow(loginId);
        DiagnosisResult target = diagnosisResultRepository.findByIdAndMember(id, member)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "診断履歴が見つかりません。"));
        diagnosisResultRepository.delete(target);
    }

    private ComputedResult evaluate(DiagnosisMode mode, List<DiagnosisAnswerRequest> answers) {
        List<Question> questions = DiagnosisQuestionBank.getQuestions(mode);
        Map<Integer, Integer> answerMap = toValidatedAnswerMap(questions, answers);

        Map<Axis, Integer> sumByAxis = new EnumMap<>(Axis.class);
        Map<Axis, Integer> countByAxis = new EnumMap<>(Axis.class);
        for (Axis axis : Axis.values()) {
            sumByAxis.put(axis, 0);
            countByAxis.put(axis, 0);
        }

        for (Question q : questions) {
            int score = answerMap.get(q.id());
            sumByAxis.merge(q.axis(), score * q.direction(), Integer::sum);
            countByAxis.merge(q.axis(), 1, Integer::sum);
        }

        int eiPercent = toPercent(sumByAxis.get(Axis.EI), countByAxis.get(Axis.EI));
        int snPercent = toPercent(sumByAxis.get(Axis.SN), countByAxis.get(Axis.SN));
        int tfPercent = toPercent(sumByAxis.get(Axis.TF), countByAxis.get(Axis.TF));
        int jpPercent = toPercent(sumByAxis.get(Axis.JP), countByAxis.get(Axis.JP));

        String code = (sumByAxis.get(Axis.EI) >= 0 ? "E" : "I")
                + (sumByAxis.get(Axis.SN) >= 0 ? "S" : "N")
                + (sumByAxis.get(Axis.TF) >= 0 ? "T" : "F")
                + (sumByAxis.get(Axis.JP) >= 0 ? "J" : "P");

        return new ComputedResult(MbtiType.valueOf(code), eiPercent, snPercent, tfPercent, jpPercent);
    }

    private Map<Integer, Integer> toValidatedAnswerMap(
            List<Question> questions,
            List<DiagnosisAnswerRequest> answers) {
        if (answers.size() != questions.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "すべての質問に回答してください。");
        }
        Map<Integer, Integer> map;
        try {
            map = answers.stream().collect(Collectors.toMap(
                    DiagnosisAnswerRequest::questionId,
                    DiagnosisAnswerRequest::score));
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "質問 ID が重複しています。");
        }

        for (Question q : questions) {
            Integer score = map.get(q.id());
            if (score == null || score == 0 || score < -2 || score > 2) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "回答内容が不正です。");
            }
        }
        return map;
    }

    private int toPercent(int sum, int questionCount) {
        double maxAbs = 2.0 * questionCount;
        return (int) Math.round(((sum + maxAbs) / (2.0 * maxAbs)) * 100.0);
    }

    private Member findMemberOrThrow(String loginId) {
        return memberRepository.findByLoginId(loginId)
                .orElseThrow(() -> new IllegalStateException("会員が見つかりません: " + loginId));
    }

    private record ComputedResult(
            MbtiType mbtiType,
            int eiPercent,
            int snPercent,
            int tfPercent,
            int jpPercent) {
    }
}
