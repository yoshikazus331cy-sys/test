package com.example.mypage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF 対策を有効にする（API も除外しない）。
                // spa() は React などの SPA 向けの設定で、次のように動く。
                //   1. サーバーがトークンを「XSRF-TOKEN」という Cookie に入れて渡す
                //   2. React がその値を「X-XSRF-TOKEN」ヘッダーに入れて POST する
                //   3. サーバーが Cookie とヘッダーの値を照らし合わせ、違えば 403 で拒否する
                .csrf(csrf -> csrf.spa())

                // トップ画面向け API（ログイン状態確認、新規会員登録、かんたん診断 12問）と /error は未ログインでも利用可能。
                // 詳しい診断（20問）・診断履歴・会員マイページはログインが必要。
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/status",
                                "/api/auth/register",
                                "/api/diagnosis/simple/**",
                                "/error")
                        .permitAll()
                        .anyRequest().authenticated())

                // ログイン：POST /api/login に loginId と password を送る。
                // 画面遷移（リダイレクト）はせず、結果はステータスコードだけで返す（画面の切り替えは React が行う）
                //   成功 → 200、失敗（ID またはパスワードが違う）→ 401
                .formLogin(form -> form
                        .loginProcessingUrl("/api/login")
                        .usernameParameter("loginId")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) -> response
                                .setStatus(HttpStatus.OK.value()))
                        .failureHandler((request, response, exception) -> response
                                .setStatus(HttpStatus.UNAUTHORIZED.value())))

                // ログアウト：POST /api/logout。成功したら 200 を返すだけ
                .logout(logout -> logout
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler((request, response, authentication) -> response
                                .setStatus(HttpStatus.OK.value())))

                // 未ログインでログインが必要な API を呼んだら、ログイン画面へのリダイレクトではなく 401 を返す
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));

        return http.build();
    }

    /**
     * パスワードのハッシュ化に BCrypt を使う
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
