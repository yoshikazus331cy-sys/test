package com.example.mypage.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.example.mypage.dto.MemberResponse;
import com.example.mypage.dto.RegisterForm;
import com.example.mypage.entity.MbtiType;
import com.example.mypage.entity.Member;
import com.example.mypage.repository.MemberRepository;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private MemberService memberService;

    @Test
    void registerHashesPasswordAndSavesMember() {
        RegisterForm form = new RegisterForm("newuser", "secret123", "テスト太郎", "taro@example.com");
        when(memberRepository.existsByLoginId("newuser")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$hashed");
        when(memberRepository.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0));

        MemberResponse response = memberService.register(form);

        assertEquals("newuser", response.loginId());
        assertEquals("テスト太郎", response.nickname());
        assertEquals("taro@example.com", response.email());
    }

    @Test
    void registerThrowsConflictWhenLoginIdAlreadyExists() {
        RegisterForm form = new RegisterForm("member01", "secret123", "重複", "dup@example.com");
        when(memberRepository.existsByLoginId("member01")).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> memberService.register(form));
    }

    @Test
    void updateMbtiTypeUpdatesOnlyMbtiField() {
        Member member = new Member();
        member.setLoginId("member01");
        member.setNickname("花子");
        when(memberRepository.findByLoginId("member01")).thenReturn(Optional.of(member));
        when(memberRepository.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0));

        MemberResponse response = memberService.updateMbtiType("member01", MbtiType.ENFJ);

        assertEquals(MbtiType.ENFJ, response.mbtiType());
        assertEquals("花子", response.nickname());
    }
}
