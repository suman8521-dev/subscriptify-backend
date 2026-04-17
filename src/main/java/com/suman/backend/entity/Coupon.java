
package com.suman.backend.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import lombok.Data;

@Entity
@Data
public class Coupon {

  @Id private String code;

  private int discountPercent; // 10, 20
  private LocalDate expiryDate;
  private boolean active;
}
