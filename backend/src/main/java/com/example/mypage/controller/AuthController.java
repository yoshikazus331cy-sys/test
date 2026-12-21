package com.example.mypage.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.mypage.dto.AuthStatusResponse;
import com.example.mypage.dto.MemberResponse;
import com.example.mypage.dto.RegisterForm;
import com.example.mypage.service.MemberService;

import jakarta.validation.Valid;

/**
 * ログイン状態の確認と新規会員登録を行う API。
 * ログイン（POST /api/login）とログアウト（POST /api/logout）は
 * Spring Security が処理するので、ここには書かない（SecurityConfig を参照）。
 */
@RestController
public class AuthController {

    private final MemberService memberService;

    public AuthController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/api/auth/status")
    public AuthStatusResponse status(@AuthenticationPrincipal UserDetails user) {
        // 未ログインのときは user が null になる
        if (user == null) {
            return new AuthStatusResponse(false, null);
        }
        return new AuthStatusResponse(true, user.getUsername());
    }

    @PostMapping("/api/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse register(@Valid @RequestBody RegisterForm form) {
        return memberService.register(form);
    }
}
