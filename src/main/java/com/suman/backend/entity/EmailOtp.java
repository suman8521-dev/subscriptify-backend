
package com.suman.backend.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import lombok.Data;

@Entity
@Data
public class EmailOtp {

  @Id private String id;
  private String email;
  private String otp;
  private boolean verified;
  private LocalDateTime expiryTime;
}
