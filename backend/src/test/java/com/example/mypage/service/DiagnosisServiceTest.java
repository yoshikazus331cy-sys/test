package com.example.mypage.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.mypage.dto.DiagnosisAnswerRequest;
import com.example.mypage.dto.DiagnosisResultResponse;
import com.example.mypage.entity.DiagnosisMode;
import com.example.mypage.entity.DiagnosisResult;
import com.example.mypage.entity.MbtiType;
import com.example.mypage.entity.Member;
import com.example.mypage.repository.DiagnosisResultRepository;
import com.example.mypage.repository.MemberRepository;
import com.example.mypage.service.DiagnosisQuestionBank.Question;

@ExtendWith(MockitoExtension.class)
class DiagnosisServiceTest {

    @Mock
    private DiagnosisResultRepository diagnosisResultRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private DiagnosisService diagnosisService;

    @Test
    void simpleQuestionsHas12ItemsAndDetailHas20Items() {
        assertEquals(12, diagnosisService.getQuestions(DiagnosisMode.SIMPLE).size());
        assertEquals(20, diagnosisService.getQuestions(DiagnosisMode.DETAIL).size());
    }

    @Test
    void diagnoseSimpleReturnsEstjWhenAllQuestionsLeanPositivePole() {
        List<DiagnosisAnswerRequest> answers = DiagnosisQuestionBank.getQuestions(DiagnosisMode.SIMPLE).stream()
                .map(q -> new DiagnosisAnswerRequest(q.id(), q.direction() * 2))
                .toList();

        DiagnosisResultResponse response = diagnosisService.diagnoseSimple(answers);

        assertNull(response.id());
        assertEquals(DiagnosisMode.SIMPLE, response.mode());
        assertEquals(MbtiType.ESTJ, response.mbtiType());
        assertEquals(100, response.eiPercent());
        assertEquals(100, response.snPercent());
        assertEquals(100, response.tfPercent());
        assertEquals(100, response.jpPercent());
    }

    @Test
    void diagnoseSimpleRejectsIncompleteAnswers() {
        List<DiagnosisAnswerRequest> partial = List.of(new DiagnosisAnswerRequest(1, 2));

        assertThrows(ResponseStatusException.class, () -> diagnosisService.diagnoseSimple(partial));
    }

    @Test
    void diagnoseDetailSavesResultForMemberAsInfp() {
        Member member = new Member();
        member.setId(1L);
        member.setLoginId("member01");
        when(memberRepository.findByLoginId("member01")).thenReturn(Optional.of(member));
        when(diagnosisResultRepository.save(any(DiagnosisResult.class))).thenAnswer(inv -> {
            DiagnosisResult entity = inv.getArgument(0);
            entity.setId(10L);
            return entity;
        });

        List<DiagnosisAnswerRequest> answers = DiagnosisQuestionBank.getQuestions(DiagnosisMode.DETAIL).stream()
                .map((Question q) -> new DiagnosisAnswerRequest(q.id(), -q.direction() * 2))
                .toList();

        DiagnosisResultResponse response = diagnosisService.diagnoseDetail("member01", answers);

        assertEquals(10L, response.id());
        assertEquals(DiagnosisMode.DETAIL, response.mode());
        assertEquals(MbtiType.INFP, response.mbtiType());
        assertEquals(0, response.eiPercent());
        assertEquals(0, response.snPercent());
        assertEquals(0, response.tfPercent());
        assertEquals(0, response.jpPercent());
        verify(diagnosisResultRepository).save(any(DiagnosisResult.class));
    }

    @Test
    void deleteHistoryDeletesOwnedResultAndRejectsMissingOne() {
        Member member = new Member();
        member.setId(1L);
        member.setLoginId("member01");
        DiagnosisResult owned = new DiagnosisResult();
        owned.setId(5L);
        owned.setMember(member);

        when(memberRepository.findByLoginId("member01")).thenReturn(Optional.of(member));
        when(diagnosisResultRepository.findByIdAndMember(5L, member)).thenReturn(Optional.of(owned));
        when(diagnosisResultRepository.findByIdAndMember(99L, member)).thenReturn(Optional.empty());

        diagnosisService.deleteHistory("member01", 5L);
        verify(diagnosisResultRepository).delete(owned);

        assertThrows(ResponseStatusException.class, () -> diagnosisService.deleteHistory("member01", 99L));
    }
}
