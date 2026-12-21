package com.example.mypage.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.mypage.entity.DiagnosisResult;
import com.example.mypage.entity.Member;

public interface DiagnosisResultRepository extends JpaRepository<DiagnosisResult, Long> {

    List<DiagnosisResult> findByMemberOrderByCreatedAtDescIdDesc(Member member);

    Optional<DiagnosisResult> findByIdAndMember(Long id, Member member);
}
