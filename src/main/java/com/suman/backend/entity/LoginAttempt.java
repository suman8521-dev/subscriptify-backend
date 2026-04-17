package com.suman.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

@Entity
public class LoginAttempt {
    @Id
    private String id;
    private String email;
    private int attempts;
    private LocalDateTime lastAttempt;

    // getters and setters
}

