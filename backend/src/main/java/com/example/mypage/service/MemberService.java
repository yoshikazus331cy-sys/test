package com.example.mypage.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.mypage.dto.MemberForm;
import com.example.mypage.dto.MemberResponse;
import com.example.mypage.dto.RegisterForm;
import com.example.mypage.entity.MbtiType;
import com.example.mypage.entity.Member;
import com.example.mypage.repository.MemberRepository;

/**
 * 会員情報の登録・取得・更新を行う。
 */
@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 新規会員を登録する
     */
    public MemberResponse register(RegisterForm form) {
        if (memberRepository.existsByLoginId(form.loginId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "このログイン ID はすでに使われています。");
        }
        Member member = new Member();
        member.setLoginId(form.loginId());
        member.setPassword(passwordEncoder.encode(form.password()));
        member.setNickname(form.nickname());
        member.setEmail(form.email());
        Member saved = memberRepository.save(member);
        return MemberResponse.from(saved);
    }

    /**
     * ログイン ID で会員情報を取得する
     */
    public MemberResponse getMemberInfo(String loginId) {
        return MemberResponse.from(findMemberOrThrow(loginId));
    }

    /**
     * ログイン ID の会員情報を、フォームの値で更新する
     */
    public MemberResponse updateMemberInfo(String loginId, MemberForm form) {
        Member member = findMemberOrThrow(loginId);
        member.setNickname(form.nickname());
        member.setEmail(form.email());
        member.setMbtiType(form.mbtiType());
        member.setBio(form.bio());
        Member saved = memberRepository.save(member);
        return MemberResponse.from(saved);
    }

    /**
     * 診断結果の MBTI タイプだけを会員プロフィールに反映する
     */
    public MemberResponse updateMbtiType(String loginId, MbtiType mbtiType) {
        Member member = findMemberOrThrow(loginId);
        member.setMbtiType(mbtiType);
        Member saved = memberRepository.save(member);
        return MemberResponse.from(saved);
    }

    // ログイン ID で会員を探す。見つからなければ例外を投げる
    private Member findMemberOrThrow(String loginId) {
        return memberRepository.findByLoginId(loginId)
                .orElseThrow(() -> new IllegalStateException("会員が見つかりません: " + loginId));
    }
}
