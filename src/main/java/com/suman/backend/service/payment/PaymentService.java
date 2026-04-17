package com.suman.backend.service.payment;

import com.suman.backend.entity.Subscription;
import org.json.JSONObject;
public interface PaymentService {



    /**
     * Create a payment order (PaymentIntent)
     * @param amountInRupees amount in rupees
     * @param currency currency code (INR/USD)
     * @return JSON containing paymentIntentId + clientSecret
     */
    JSONObject createOrder(int amountInRupees, String currency, Subscription subscription);

    /**
     * Verify payment status
     * @param paymentIntentId Stripe PaymentIntent ID
     * @return true if payment succeeded
     */
    boolean verifyPayment(String paymentIntentId);
}
