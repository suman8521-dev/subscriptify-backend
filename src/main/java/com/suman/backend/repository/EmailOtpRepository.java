package com.suman.backend.repository;

import com.suman.backend.entity.EmailOtp;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailOtpRepository extends JpaRepository<EmailOtp, String> {

  Optional<EmailOtp> findByEmail(String email);

  void deleteByEmail(String email);
}
