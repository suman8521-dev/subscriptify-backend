package com.suman.backend.service;

import com.suman.backend.common.PlanType;
import com.suman.backend.common.UUIDGeneratorService;
import com.suman.backend.entity.Coupon;
import com.suman.backend.entity.Subscription;
import com.suman.backend.entity.User;
import com.suman.backend.repository.CouponRepository;
import com.suman.backend.repository.SubscriptionRepository;
import com.suman.backend.service.payment.PaymentService;
import jakarta.transaction.Transactional;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
@Service
@Transactional
public class SubscriptionService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private PaymentService paymentService;
    @Autowired
    private UUIDGeneratorService uuidGeneratorService;

    public JSONObject activateOrUpgradePlan(
            PlanType newPlan,
            User user,
            String couponCode
    ) {

        Subscription subscription =
                subscriptionRepository.findByUserAndActiveTrue(user)
                        .orElseThrow(() -> new IllegalStateException("No active subscription"));

        validateUpgrade(subscription.getPlanType(), newPlan);

        int payableAmount = newPlan.getPrice();

        if (subscription.getPlanType().isPaid()) {
            int usedAmount = calculateProration(subscription);
            payableAmount = Math.max(newPlan.getPrice() - usedAmount, 0);
        }

        payableAmount = applyCoupon(payableAmount, couponCode);

        JSONObject orderJson =
                paymentService.createOrder(payableAmount, "INR", subscription);

        JSONObject response = new JSONObject();
        response.put("clientSecret", orderJson.getString("clientSecret"));
        response.put("paymentIntentId", orderJson.getString("paymentIntentId"));
        response.put("subscriptionId", subscription.getId());
        response.put("amount", payableAmount);

        return response;
    }

    private void validateUpgrade(PlanType current, PlanType next) {
        if (next.getTier() > current.getTier()) return;
        if (next.getTier() == current.getTier()
                && next.getDurationMonths() > current.getDurationMonths()) return;
        throw new IllegalStateException("Only upgrade allowed");
    }

    private int calculateProration(Subscription sub) {
        int totalDays = (int) ChronoUnit.DAYS.between(sub.getStartDate(), sub.getEndDate());
        int usedDays = (int) ChronoUnit.DAYS.between(sub.getStartDate(), LocalDate.now());
        return (sub.getPaidAmount() * usedDays) / Math.max(totalDays, 1);
    }

    private int applyCoupon(int amount, String code) {
        if (code == null || code.isBlank()) return amount;

        Coupon coupon = couponRepository.findById(code)
                .orElseThrow(() -> new IllegalArgumentException("Invalid coupon"));

        if (!coupon.isActive() || coupon.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Coupon expired");
        }

        return amount - (amount * coupon.getDiscountPercent()) / 100;
    }

    @Transactional
    public void assignFreePlanSafely(User user) {

        // Deactivate ANY active plan (extra safety)
        subscriptionRepository.findByUserAndActiveTrue(user)
                .ifPresent(sub -> {
                    sub.setActive(false);
                    subscriptionRepository.save(sub);
                });

        // Check if FREE already exists
        Optional<Subscription> freeSubOpt =
                subscriptionRepository.findByUserAndPlanType(user, PlanType.FREE);

        Subscription freeSub;

        if (freeSubOpt.isPresent()) {
            freeSub = freeSubOpt.get();
        } else {
            freeSub = new Subscription();
            freeSub.setId(uuidGeneratorService.generateUUID(1));
            freeSub.setPlanType(PlanType.FREE);
            freeSub.setUser(user);
        }

        freeSub.setStartDate(LocalDate.now());
        freeSub.setEndDate(LocalDate.now().plusMonths(1));
        freeSub.setPaidAmount(0);
        freeSub.setActive(true);

        subscriptionRepository.save(freeSub);
    }

    public int getMaxHits(Subscription sub) {
        if (sub == null) return 0;
        return switch (sub.getPlanType().getTier()) {
            case 0 -> 5;               // FREE
            case 1 -> 20;              // BASIC
            case 2 -> Integer.MAX_VALUE; // PREMIUM unlimited
            default -> 0;
        };
    }


    public Subscription findByUserAndActiveTrue(User user) {
       return subscriptionRepository.findByUserAndActiveTrue(user).orElseThrow();
    }
}
