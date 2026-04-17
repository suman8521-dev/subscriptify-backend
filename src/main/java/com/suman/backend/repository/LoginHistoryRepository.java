package com.suman.backend.repository;

import com.suman.backend.entity.LoginHistory;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoginHistoryRepository extends JpaRepository<LoginHistory, String> {
  Optional<LoginHistory> findTopByUserIdOrderByLoginTimeDesc(String userId);

    @Query("SELECT l FROM LoginHistory l WHERE l.userId = :userId ORDER BY l.loginTime DESC")
    List<LoginHistory> findAllByUserIdOrderByLoginTimeDesc(@Param("userId") String userId);


}
