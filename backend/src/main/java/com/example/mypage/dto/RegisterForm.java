package com.example.mypage.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 新規会員登録フォーム（POST /api/auth/register のリクエスト）
 */
public record RegisterForm(
        @NotBlank @Size(min = 3, max = 50) @Pattern(regexp = "^[a-zA-Z0-9_-]+$") String loginId,
        @NotBlank @Size(min = 6, max = 100) String password,
        @NotBlank @Size(max = 50) String nickname,
        @NotBlank @Email String email) {
}
