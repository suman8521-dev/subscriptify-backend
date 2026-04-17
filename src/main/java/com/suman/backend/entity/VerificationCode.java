package com.suman.backend.entity;

import java.util.Date;

import jakarta.persistence.*;

import lombok.*;

import org.hibernate.annotations.GenericGenerator;

@Getter
@Setter
@Builder
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "verification_codes")
public class VerificationCode {
  @Id
  @GeneratedValue(generator = "uuid")
  @GenericGenerator(name = "uuid", strategy = "uuid2")
  private String id;

  @Column(length = 6)
  private String code;

  @Column(length = 100)
  private String email;

  @Enumerated(EnumType.STRING)
  private CodeType type;

  private Date expiryDate;

  private boolean used = false;

  public enum CodeType {
    ACCOUNT_ACTIVATION,
    PASSWORD_RESET
  }

  public boolean isExpired() {
    return new Date().after(this.expiryDate);
  }
}
