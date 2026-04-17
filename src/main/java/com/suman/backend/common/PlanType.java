
package com.suman.backend.common;

public enum PlanType {
  FREE(0, 1, 0),
  BASIC_1M(1, 1, 99),
  BASIC_3M(1, 3, 199),
  PREMIUM_1M(2, 1, 199),
  PREMIUM_6M(2, 6, 399);

  private final int tier; // FREE=0, BASIC=1, PREMIUM=2
  private final int durationMonths;
  private final int price;

  PlanType(int tier, int durationMonths, int price) {
    this.tier = tier;
    this.durationMonths = durationMonths;
    this.price = price;
  }

  public int getTier() {
    return tier;
  }

  public int getDurationMonths() {
    return durationMonths;
  }

  public int getPrice() {
    return price;
  }

  public boolean isPaid() {
    return this != FREE;
  }
}
