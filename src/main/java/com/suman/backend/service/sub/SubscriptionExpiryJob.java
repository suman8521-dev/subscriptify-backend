package com.suman.backend.service.sub;

import com.suman.backend.entity.Subscription;
import com.suman.backend.repository.SubscriptionRepository;
import com.suman.backend.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
@Component
@EnableScheduling
public class SubscriptionExpiryJob {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private SubscriptionService subscriptionService;

    @Scheduled(cron = "0 0 0 * * ?") // daily midnight
    public void expirePlans() {

        List<Subscription> expired =
                subscriptionRepository
                        .findByActiveTrueAndEndDateLessThanEqual(LocalDate.now());

        for (Subscription sub : expired) {

            // 🔒 SAFETY CHECK
            if (!sub.isActive()) continue;

            // 1️⃣ Deactivate expired subscription
            sub.setActive(false);
            subscriptionRepository.save(sub);

            // 2️⃣ Assign FREE plan ONCE per user
            subscriptionService.assignFreePlanSafely(sub.getUser());
        }
    }


}
