package com.example.mypage.entity;

/**
 * MBTI の 16 タイプを表す列挙型（enum）。
 * 決まった 16 種類の値だけを許可することで、不正な文字列が保存されるのを防ぐ。
 */
public enum MbtiType {
    INTJ, INTP, ENTJ, ENTP,
    INFJ, INFP, ENFJ, ENFP,
    ISTJ, ISFJ, ESTJ, ESFJ,
    ISTP, ISFP, ESTP, ESFP
}
