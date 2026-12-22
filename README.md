# MBTI 性格診断・会員マイページ

**「会員登録なしですぐ試せる 12 問のかんたん診断」と「会員限定の 20 問の詳しい診断・履歴管理」をひとつにまとめた自己分析 Web アプリケーションです。**  
就職活動や自己理解のために気軽に MBTI の傾向を知りたい人から、アカウント登録をして過去の診断結果の推移やプロフィールを振り返りたい人まで、段階的に利用できる課題を解決します。

---

## 目次

1. [開発した背景や理由](#1-開発した背景や理由)
2. [主な機能](#2-主な機能)
3. [アプリケーションのデモ（スクリーンショット）](#3-アプリケーションのデモスクリーンショット)
4. [主な使用技術（技術スタック）](#4-主な使用技術技術スタック)
5. [データベース設計（ER 図）](#5-データベース設計er-図)
6. [ローカル環境での起動方法](#6-ローカル環境での起動方法)
7. [生成AIの活用について](#7-生成aiの活用について)

---

## 1. 開発した背景や理由

### ターゲットと解決したい課題

- **ターゲット**：自分の性格傾向を手早く知りたい学生・社会人、および自己分析の記録を残して比較したい利用者
- **解決したい課題**：
  - 多くの性格診断サイトは質問数が多く、少し試したいだけの段階ではハードルが高い。
  - 一方で、簡易診断だけでは結果を後から見返したり、プロフィール情報と紐づけて管理したりしにくい。
- **解決アプローチ**：
  - トップページから未ログインのまま **全 12 問のかんたん診断** をすぐに体験できるようにしました。
  - アカウントを新規登録・ログインした会員には **全 20 問の詳しい診断** を開放し、4 軸の割合（E/I・S/N・T/F・J/P）を MySQL に保存してマイページで振り返り・プロフィール反映・削除ができるようにしました。

### 工夫した点

- **未ログイン機能と会員限定機能のアクセス制御をサーバー側で徹底**
  - React の画面分岐だけでなく、Spring Security（[SecurityConfig.java](backend/src/main/java/com/example/mypage/config/SecurityConfig.java)）で `/api/diagnosis/simple/**` と `/api/auth/register` のみを `permitAll()` とし、`/api/diagnosis/detail/**`・`/api/diagnosis/history/**`・`/api/member/**` は未認証時に `401 Unauthorized` を返す設計にしました。
- **12 問・20 問の判定ロジックの共通化**
  - [DiagnosisQuestionBank.java](backend/src/main/java/com/example/mypage/service/DiagnosisQuestionBank.java) と [DiagnosisService.java](backend/src/main/java/com/example/mypage/service/DiagnosisService.java) で、順転項目・逆転項目（`direction: +1 / -1`）と 4 段階回答（`-2, -1, +1, +2`）の集計処理を共通化し、回答数不足や質問 ID 重複、不正スコアをサーバー側で検証するようにしました。
- **他会員の診断履歴を操作できない設計**
  - 履歴の取得・削除では `@AuthenticationPrincipal` から取得したログイン ID をもとに `findByIdAndMember` で所有権を確認し、本人以外のデータを削除できないようにしています。

### 苦労した点・つまずいたところと解決方法

- **SPA（React）と Spring Security の CSRF トークン連携**
  - 会員登録・ログイン・診断送信・履歴削除（POST / DELETE）において CSRF 保護を有効にしたまま通信するため、Spring Security 側で `csrf.spa()` を設定し、フロントエンドの共通通信処理（[client.js](frontend/src/api/client.js)）で `XSRF-TOKEN` Cookie を読み取り `X-XSRF-TOKEN` ヘッダーへ付与する形に統一しました。Cookie 未取得時は自動で `/api/auth/status` を事前取得してトークンを確保するようにしています。
- **React 19 の ESLint ルール（`set-state-in-effect`）への対応**
  - 12 問モードと 20 問モードで同じ [DiagnosisPage.jsx](frontend/src/pages/DiagnosisPage.jsx) を再利用した際、`useEffect` 内で同期的に状態をリセットすると ESLint エラーが発生しました。ルート定義（[App.jsx](frontend/src/App.jsx)）でモードごとに異なる `key` を渡してコンポーネントを cleanly に再マウントする構成へ見直すことで解消しました。

---

## 2. 主な機能

| 機能                                   | 対象         | 概要                                                                                 |
| -------------------------------------- | ------------ | ------------------------------------------------------------------------------------ |
| **トップページ**                       | 全員         | かんたん診断（12 問）と詳しい診断（20 問）の案内、ログイン状態に応じた導線表示       |
| **かんたん診断（全 12 問）**           | 未ログイン可 | 各軸 3 問の 4 段階回答から MBTI タイプと 4 軸バランスを判定（DB 保存なし）           |
| **新規会員登録・ログイン／ログアウト** | 全員         | BCrypt ハッシュ化による会員登録、セッション認証、CSRF 対策付きログイン・ログアウト   |
| **詳しい診断（全 20 問）**             | ログイン会員 | 各軸 5 問の診断を実行し、4 軸の割合とともに結果を MySQL へ保存                       |
| **会員マイページ・診断履歴管理**       | ログイン会員 | プロフィール表示・編集、保存した診断履歴の一覧表示、プロフィールへの反映、履歴の削除 |

---

## 3. アプリケーションのデモ（スクリーンショット）

ローカル環境で動作確認した各画面のスクリーンショットです。

- **トップページ（未ログイン時）**
  ![トップページ](docs/images/top.png)
- **新規会員登録**
  ![新規会員登録](docs/images/register.png)
- **ログイン画面**
  ![ログイン画面](docs/images/login.png)
- **会員マイページ（プロフィール編集・詳しい診断の履歴管理）**
  ![会員マイページ](docs/images/member.png)
- **かんたん診断（全 12 問）の診断結果画面**
  ![かんたん診断の診断結果画面](docs/images/diagnosis-simple.png)
- **詳しい診断（全 20 問）・診断結果画面**
  ![詳しい診断](docs/images/diagnosis-detail.png)

---

## 4. 主な使用技術（技術スタック）

| カテゴリ                         | 使用技術                                                                           |
| -------------------------------- | ---------------------------------------------------------------------------------- |
| **Frontend**                     | React 19 / JavaScript (ES Modules) / React Router 8 / CSS                          |
| **Backend**                      | Java 21 / Spring Boot 4.0.10（Spring Web MVC / Spring Data JPA / Bean Validation） |
| **Authentication**               | Spring Security（フォームログイン・セッション管理・BCrypt・SPA CSRF 対策）         |
| **Database**                     | MySQL 8.4                                                                          |
| **Infrastructure / Environment** | Docker / Docker Compose                                                            |
| **Build tool / Quality**         | Maven（Maven Wrapper `mvnw`） / Vite 8 / ESLint 10 / JUnit 5・Mockito・MockMvc     |

---

## 5. データベース設計（ER 図）

会員テーブル（`members`）と詳しい診断の結果テーブル（`diagnosis_results`）を **1 対多** で関連付けています。

```mermaid
erDiagram
    members ||--o{ diagnosis_results : "has many"

    members {
        BIGINT id PK "主キー（自動採番）"
        VARCHAR login_id UK "ログインID（NOT NULL / 一意）"
        VARCHAR password "パスワード（BCryptハッシュ / NOT NULL）"
        VARCHAR nickname "ニックネーム"
        VARCHAR email "メールアドレス"
        VARCHAR mbti_type "MBTIタイプ（Enum文字列）"
        VARCHAR bio "自己紹介（最大200文字）"
    }

    diagnosis_results {
        BIGINT id PK "主キー（自動採番）"
        BIGINT member_id FK "会員ID（members.id / NOT NULL）"
        VARCHAR mode "診断モード（DETAIL / NOT NULL）"
        VARCHAR mbti_type "判定されたMBTIタイプ（NOT NULL）"
        INT ei_percent "E側の割合 0-100（NOT NULL）"
        INT sn_percent "S側の割合 0-100（NOT NULL）"
        INT tf_percent "T側の割合 0-100（NOT NULL）"
        INT jp_percent "J側の割合 0-100（NOT NULL）"
        DATETIME created_at "診断日時（NOT NULL）"
    }
```

---

## 6. ローカル環境での起動方法

### 必要環境

- **Java 21**
- **Node.js 22 以上**（npm 含む）
- **Docker Desktop**（Docker Compose が利用できる状態）

### 起動手順

#### ① リポジトリの取得

```bash
git clone https://github.com/yoshikazus331cy-sys/test.git
cd test
```

#### ② 環境変数ファイル（`.env`）の作成

リポジトリ直下の `.env.example` をコピーして `.env` を作成し、`ここに自分で決めた...` の箇所を半角英数字で設定してください。

```bash
cp .env.example .env
```

- `INITIAL_MEMBER_LOGIN_ID` / `INITIAL_MEMBER_PASSWORD` に設定した内容で、初回起動時にテスト用の初期会員が 1 名自動作成されます。
- 画面上の「新規登録」から新しいアカウントを追加することも可能です。

#### ③ MySQL の起動（Docker Compose）

```bash
docker compose up -d
```

#### ④ バックエンド（Spring Boot）の起動

リポジトリのルート（または `backend` フォルダ）で以下のコマンドを実行します（`http://localhost:8080` で起動します）。

- **Windows（PowerShell / コマンドプロンプト）**：

```powershell
.\backend\mvnw.cmd -f backend\pom.xml spring-boot:run
```

- **macOS / Linux**：

```bash
./backend/mvnw -f backend/pom.xml spring-boot:run
```

※ IntelliJ IDEA や Eclipse を使う場合は、`backend` フォルダを Maven プロジェクトとして開き、[MypageApplication.java](backend/src/main/java/com/example/mypage/MypageApplication.java) を実行してください。

#### ⑤ フロントエンド（React / Vite）の起動

別のターミナルを開き、以下を実行します（Vite のプロキシ設定により `/api` への通信は `localhost:8080` へ転送されます）。

```bash
cd frontend
npm install   # 初回のみ
npm run dev
```

#### ⑥ ブラウザで確認

ブラウザで **http://localhost:5173** を開きます。

- 未ログインのまま「かんたん診断（全 12 問）」を実行できます。
- 「アカウント登録する」または「ログイン（`.env` で設定した ID / パスワード）」を行うと、「詳しい診断（全 20 問）」およびマイページでの履歴管理が利用できます。

### テスト・ビルド確認コマンド

```bash
# バックエンドテスト（単体・セキュリティテスト）
./backend/mvnw -f backend/pom.xml test

# フロントエンド Lint・ビルド確認
cd frontend
npm run lint
npm run build
```

## 7. 生成AIの活用について

本アプリケーションの開発では、GeminiとAntgrabtyを使用しました。

- **Gemini**：山のように出てくる疑問点の解決
- \*\*Antigravity：フロントエンド・バックエンドのコード実装、エラー解消の調査等

### 自身で考えて決めた部分

- **企画構成**：本来フロントエンドだけで完結するのですが、提出物としての評価基準を満たしていないため、会員登録なしで試せる「12 問のかんたん診断」と、ログイン後に履歴を保存できる「20 問の詳しい診断」の 2 段階構成にすることにしました。
- **問題の厳選**：問題を１００個Geminiに出力してもらいその中でわかりやすい問題を選びました。

### 自身で確認・対応した部分

- \*\*ローカル環境での動作確認
- \*\*スクリーンショットの取得
- \*\*READMEの編集
