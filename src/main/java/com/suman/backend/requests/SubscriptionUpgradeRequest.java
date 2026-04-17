package com.suman.backend.requests;

import com.suman.backend.common.PlanType;

import lombok.Data;

@Data
public class SubscriptionUpgradeRequest {

  private PlanType planType; // BASIC_1M / PREMIUM_1M / PREMIUM_6M
  private String couponCode; // optional
}
