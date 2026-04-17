package com.suman.backend.service.sub;

import com.suman.backend.common.PlanType;
import com.suman.backend.entity.UserDetailsImpl;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PlanSecurityAspect {

    @Before("@annotation(requiredPlan)")
    public void checkPlan(JoinPoint jp, RequiredPlan requiredPlan) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

        PlanType userPlan = userDetails.user()
                .getSubscription()
                .getPlanType();

        if (userPlan.ordinal() < requiredPlan.value().ordinal()) {
            throw new AccessDeniedException("Upgrade your plan");
        }
    }
}
