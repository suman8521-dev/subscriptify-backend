
package com.suman.backend.entity;

import com.suman.backend.common.PlanType;

import java.time.LocalDate;

import com.suman.backend.email.Feature;
import com.suman.backend.email.PlanFeatureResolver;
import jakarta.persistence.*;

import lombok.Data;

@Data
@Entity
public class Subscription {

  @Id private String id;

  @Enumerated(EnumType.STRING)
  private PlanType planType;

  private LocalDate startDate;
  private LocalDate endDate;
  private boolean active;

  private int paidAmount;

  @ManyToOne
  @JoinColumn(name = "user_id")
  private User user;

    public boolean hasFeature(Feature feature) {
        return PlanFeatureResolver
                .resolve(this.getPlanType())
                .contains(feature);
    }

}
