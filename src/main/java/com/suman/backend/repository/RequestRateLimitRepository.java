package com.suman.backend.repository;

import com.suman.backend.entity.RequestRateLimitRecord;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RequestRateLimitRepository extends JpaRepository<RequestRateLimitRecord, String> {
  Optional<RequestRateLimitRecord> findBySessionIdAndUrlPath(String sessionId, String urlPath);
}
