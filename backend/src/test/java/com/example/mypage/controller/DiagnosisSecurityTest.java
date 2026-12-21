package com.example.mypage.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.mypage.config.SecurityConfig;
import com.example.mypage.dto.DiagnosisQuestionDto;
import com.example.mypage.dto.DiagnosisResultResponse;
import com.example.mypage.dto.MemberResponse;
import com.example.mypage.entity.DiagnosisMode;
import com.example.mypage.entity.MbtiType;
import com.example.mypage.service.DiagnosisService;
import com.example.mypage.service.MemberService;

@WebMvcTest(controllers = { DiagnosisController.class, AuthController.class })
@Import(SecurityConfig.class)
class DiagnosisSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DiagnosisService diagnosisService;

    @MockitoBean
    private MemberService memberService;

    @Test
    void guestCanFetchAndSubmitSimpleDiagnosis() throws Exception {
        when(diagnosisService.getQuestions(DiagnosisMode.SIMPLE))
                .thenReturn(List.of(new DiagnosisQuestionDto(1, "EI", "質問1")));
        when(diagnosisService.diagnoseSimple(any()))
                .thenReturn(new DiagnosisResultResponse(null, DiagnosisMode.SIMPLE, MbtiType.INFP, 25, 25, 25, 25, null));

        mockMvc.perform(get("/api/diagnosis/simple/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(post("/api/diagnosis/simple")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answers\":[{\"questionId\":1,\"score\":1}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mbtiType").value("INFP"));
    }

    @Test
    void guestIsUnauthorizedForDetailDiagnosisAndHistory() throws Exception {
        mockMvc.perform(get("/api/diagnosis/detail/questions"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/diagnosis/detail")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answers\":[{\"questionId\":1,\"score\":1}]}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/diagnosis/history"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedMemberCanFetchAndSubmitDetailDiagnosis() throws Exception {
        when(diagnosisService.getQuestions(DiagnosisMode.DETAIL))
                .thenReturn(List.of(new DiagnosisQuestionDto(1, "EI", "詳しい質問1")));
        when(diagnosisService.diagnoseDetail(eq("member01"), any()))
                .thenReturn(new DiagnosisResultResponse(
                        10L, DiagnosisMode.DETAIL, MbtiType.ENTJ, 80, 30, 90, 70, LocalDateTime.now()));

        mockMvc.perform(get("/api/diagnosis/detail/questions").with(user("member01")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(post("/api/diagnosis/detail")
                .with(user("member01"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answers\":[{\"questionId\":1,\"score\":2}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.mbtiType").value("ENTJ"));
    }

    @Test
    void guestCanRegisterAccount() throws Exception {
        when(memberService.register(any()))
                .thenReturn(new MemberResponse("newuser", "テスト太郎", "taro@example.com", null, null));

        mockMvc.perform(post("/api/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "loginId": "newuser",
                          "password": "password123",
                          "nickname": "テスト太郎",
                          "email": "taro@example.com"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loginId").value("newuser"));
    }
}
