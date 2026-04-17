package com.suman.backend.email;

import com.suman.backend.entity.Subscription;
import com.suman.backend.entity.User;
import com.suman.backend.mfa.context.CurrentUser;
import com.suman.backend.service.SubscriptionService;
import com.suman.backend.service.ratelimit.RequestRateLimitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class EmailVerificationController {

    private final EmailVerificationService emailService;
    private final SubscriptionService subscriptionService;
    private final RequestRateLimitService requestRateLimitService;

    @GetMapping("/email")
    public ResponseEntity<EmailVerificationResponse> verifyEmail(
            @RequestParam String email,
            @CurrentUser User user
    ) {
        Subscription sub = subscriptionService.findByUserAndActiveTrue(user);

        int maxHits = subscriptionService.getMaxHits(sub);

        String sessionId = user.getId(); // ya token/session id
        String urlPath = "/api/v1/verify/email";

        // Premium unlimited → skip rate limit
        if (maxHits != Integer.MAX_VALUE) {
            requestRateLimitService.checkRateLimit(sessionId, urlPath, maxHits, 1440); // 1440 mins = 1 day
        }

        return ResponseEntity.ok(emailService.verify(email, sub));
    }

}
