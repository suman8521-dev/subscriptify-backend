package com.suman.backend.repository;

import com.suman.backend.entity.VerificationCode;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VerificationCodeRepository extends JpaRepository<VerificationCode, String> {

  Optional<VerificationCode> findByEmailAndCodeAndTypeAndUsedFalse(
      String email, String code, VerificationCode.CodeType type);

  List<VerificationCode> findAllByEmailAndTypeAndUsedFalse(
      String email, VerificationCode.CodeType type);
}
