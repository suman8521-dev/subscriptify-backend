
package com.suman.backend.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import lombok.Data;

@Entity
@Table(name = "login_history")
@Data
public class LoginHistory {

  @Id private String id;
  private String userId;
  private String ipAddress;
  private String device;
  private String location;
  private LocalDateTime loginTime;
}
