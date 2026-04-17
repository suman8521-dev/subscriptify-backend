package com.suman.backend.repository;

import com.suman.backend.common.PlanType;
import com.suman.backend.entity.Subscription;
import com.suman.backend.entity.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository extends JpaRepository<Subscription, String> {

    Optional<Subscription> findByUserAndPlanType(User user, PlanType planType);
    //Expired subscriptions (today included)
    List<Subscription> findByActiveTrueAndEndDateLessThanEqual(LocalDate date);
    Optional<Subscription> findByUserAndActiveTrue(User user);
   // Optional<Payment> findBySubscriptionAndStatus(Subscription subscription, String status);
  List<Subscription> findByActiveTrueAndEndDateBefore(LocalDate date);
}
