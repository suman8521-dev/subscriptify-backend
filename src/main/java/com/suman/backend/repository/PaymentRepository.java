package com.suman.backend.repository;

import com.suman.backend.entity.Payment;
import com.suman.backend.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, String> {
    Payment findByPaymentIntentId(String paymentIntentId);

    // Find a payment for a subscription which is still 'created' (unpaid)
    Optional<Payment> findBySubscriptionAndStatus(Subscription subscription, String status);
}
