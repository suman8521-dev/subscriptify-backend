package com.suman.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
public class Payment {

    @Id
    private String id;  // UUID

    private int amount;         // in smallest currency unit (paise for INR)
    private String currency;    // e.g., "INR"
    private String status;      // "created", "succeeded", "failed"
    private String paymentIntentId;  // Stripe PaymentIntent ID
    private LocalDateTime createdAt;

    private String clientSecret;


    @ManyToOne
    @JoinColumn(name = "subscription_id")
    private Subscription subscription;
}
