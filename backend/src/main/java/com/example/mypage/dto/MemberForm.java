package com.example.mypage.dto;

import com.example.mypage.entity.MbtiType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 会員情報の編集画面から送られてくる値（POST /api/member/update のリクエスト）
 */
public record MemberForm(
        @NotBlank @Size(max = 50) String nickname,
        @NotBlank @Email String email,
        // enum 型は空ではなく null になる場合があるため、@NotBlank ではなく @NotNull で必須チェックする
        @NotNull MbtiType mbtiType,
        // 自己紹介は未入力でも保存できるように @NotBlank は付けず、最大文字数だけ制限する
        @Size(max = 200) String bio) {
}
