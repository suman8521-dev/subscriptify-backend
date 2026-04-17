package com.suman.backend.service.payment;

import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import com.suman.backend.entity.Payment;
import com.suman.backend.entity.Subscription;
import com.suman.backend.repository.PaymentRepository;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
@Service
public class StripePaymentService implements PaymentService {

    private final String stripeApiKey = "sk_test_51Sjbk7J7oLfJqEy6JaVd3skzQm8AaGInanC4sg7itMA62l433QH3IVXKbEFVn9rlzLQj48SaPPFk56bRUGtTPsBq007P7NlEQG";

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    public JSONObject createOrder(int amount, String currency, Subscription subscription) {

        try {
            Stripe.apiKey = stripeApiKey;

            Optional<Payment> existing =
                    paymentRepository.findBySubscriptionAndStatus(subscription, "created");

            if (existing.isPresent()) {
                Payment p = existing.get();
                return new JSONObject()
                        .put("paymentIntentId", p.getPaymentIntentId())
                        .put("clientSecret", p.getClientSecret());
            }

            PaymentIntent intent = PaymentIntent.create(
                    PaymentIntentCreateParams.builder()
                            .setAmount(amount * 100L)
                            .setCurrency(currency)
                            .setAutomaticPaymentMethods(
                                    PaymentIntentCreateParams.AutomaticPaymentMethods
                                            .builder()
                                            .setEnabled(true)
                                            .build()
                            )
                            .build()
            );

            Payment payment = new Payment();
            payment.setId(UUID.randomUUID().toString());
            payment.setAmount(amount);
            payment.setCurrency(currency);
            payment.setStatus("created");
            payment.setPaymentIntentId(intent.getId());
            payment.setClientSecret(intent.getClientSecret());
            payment.setCreatedAt(LocalDateTime.now());
            payment.setSubscription(subscription);

            paymentRepository.save(payment);

            return new JSONObject()
                    .put("paymentIntentId", intent.getId())
                    .put("clientSecret", intent.getClientSecret());

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public boolean verifyPayment(String paymentIntentId) {

        try {
            Stripe.apiKey = stripeApiKey;

            PaymentIntent intent = PaymentIntent.retrieve(paymentIntentId);

            if (!"succeeded".equals(intent.getStatus())) return false;

            Payment payment =
                    paymentRepository.findByPaymentIntentId(paymentIntentId);
            payment.setStatus("succeeded");
            paymentRepository.save(payment);

            return true;

        } catch (Exception e) {
            return false;
        }
    }
}
