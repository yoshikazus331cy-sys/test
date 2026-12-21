package com.example.mypage.service;

import java.util.List;

import com.example.mypage.dto.DiagnosisQuestionDto;
import com.example.mypage.entity.DiagnosisMode;

/**
 * 性格診断の質問一覧を管理する。
 * direction: +1 は軸の最初の文字（E / S / T / J）寄り、-1 は逆（I / N / F / P）寄りを示す。
 */
public final class DiagnosisQuestionBank {

    public enum Axis {
        EI, SN, TF, JP
    }

    public record Question(int id, Axis axis, int direction, String text) {
        public DiagnosisQuestionDto toDto() {
            return new DiagnosisQuestionDto(id, axis.name(), text);
        }
    }

    private static final List<Question> SIMPLE_QUESTIONS = List.of(
            // EI (3問)
            new Question(1, Axis.EI, 1, "初対面の人と話す場でも、自分から話題を振ることが多い。"),
            new Question(2, Axis.EI, -1, "大人数の集まりよりも、少人数やひとりの時間でエネルギーが回復する。"),
            new Question(3, Axis.EI, 1, "考えをまとめる前に、まず誰かに話してみることが多い。"),
            // SN (3問)
            new Question(4, Axis.SN, 1, "抽象的なアイデアよりも、具体的な事実や実例の方が理解しやすい。"),
            new Question(5, Axis.SN, -1, "目の前の手順通りにこなすより、今後の可能性や新しい発想を考える方が好きだ。"),
            new Question(6, Axis.SN, 1, "物事を説明するとき、経験した具体的なエピソードを交えて話す。"),
            // TF (3問)
            new Question(7, Axis.TF, 1, "何かを決めるとき、気持ちよりも論理的な正しさや筋道を優先する。"),
            new Question(8, Axis.TF, -1, "相手が傷つかないかなど、周囲の感情を気にかけて判断することが多い。"),
            new Question(9, Axis.TF, 1, "相談を受けたとき、共感するより先に解決策を提案したくなる。"),
            // JP (3問)
            new Question(10, Axis.JP, 1, "旅行や作業は、あらかじめスケジュールや計画を立てて進めたい。"),
            new Question(11, Axis.JP, -1, "予定をきっちり決めるより、その場の流れに合わせて柔軟に動く方が楽だ。"),
            new Question(12, Axis.JP, 1, "締切ややるべきことは、余裕を持って早めに片付けておきたい。")
    );

    private static final List<Question> DETAIL_QUESTIONS = List.of(
            // EI (5問)
            new Question(1, Axis.EI, 1, "初対面の人と話す場でも、自分から話題を振ることが多い。"),
            new Question(2, Axis.EI, -1, "大人数の集まりよりも、少人数やひとりの時間でエネルギーが回復する。"),
            new Question(3, Axis.EI, 1, "考えをまとめる前に、まず誰かに話してみることが多い。"),
            new Question(4, Axis.EI, -1, "休日は外出するより、家で自分のペースで過ごす方が落ち着く。"),
            new Question(5, Axis.EI, 1, "グループ作業では、周囲と活発に意見を交わしながら進める方が得意だ。"),
            // SN (5問)
            new Question(6, Axis.SN, 1, "抽象的なアイデアよりも、具体的な事実や実例の方が理解しやすい。"),
            new Question(7, Axis.SN, -1, "目の前の手順通りにこなすより、今後の可能性や新しい発想を考える方が好きだ。"),
            new Question(8, Axis.SN, 1, "物事を説明するとき、経験した具体的なエピソードを交えて話す。"),
            new Question(9, Axis.SN, -1, "比喩表現や未来のビジョンについて考えることにワクワクする。"),
            new Question(10, Axis.SN, 1, "新しい道具やサービスを使うときは、まず説明書や確かな手順を確認する。"),
            // TF (5問)
            new Question(11, Axis.TF, 1, "何かを決めるとき、気持ちよりも論理的な正しさや筋道を優先する。"),
            new Question(12, Axis.TF, -1, "相手が傷つかないかなど、周囲の感情を気にかけて判断することが多い。"),
            new Question(13, Axis.TF, 1, "相談を受けたとき、共感するより先に解決策を提案したくなる。"),
            new Question(14, Axis.TF, -1, "意見が対立したとき、正しさよりも場の和や関係性を保つことを重視する。"),
            new Question(15, Axis.TF, 1, "評価やフィードバックは、オブラートに包むより率直で客観的な方が助かる。"),
            // JP (5問)
            new Question(16, Axis.JP, 1, "旅行や作業は、あらかじめスケジュールや計画を立てて進めたい。"),
            new Question(17, Axis.JP, -1, "予定をきっちり決めるより、その場の流れに合わせて柔軟に動く方が楽だ。"),
            new Question(18, Axis.JP, 1, "締切ややるべきことは、余裕を持って早めに片付けておきたい。"),
            new Question(19, Axis.JP, -1, "選択肢をすぐ1つに絞るより、直前まで他の可能性を残しておきたい。"),
            new Question(20, Axis.JP, 1, "身の回りの持ち物やファイルは、決まったルールで整理されている方が落ち着く。")
    );

    private DiagnosisQuestionBank() {
    }

    public static List<Question> getQuestions(DiagnosisMode mode) {
        return mode == DiagnosisMode.SIMPLE ? SIMPLE_QUESTIONS : DETAIL_QUESTIONS;
    }
}
