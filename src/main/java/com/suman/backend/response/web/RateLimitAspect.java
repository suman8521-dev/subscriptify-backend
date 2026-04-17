package com.suman.backend.response.web;

import com.suman.backend.service.ratelimit.RequestRateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;


@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private final RequestRateLimitService rateLimitService;
    private final HttpServletRequest httpRequest;

    @Around("@annotation(rateLimited)")
    public Object rateLimitCheck(ProceedingJoinPoint joinPoint, RateLimited rateLimited) throws Throwable {
        String sessionId = httpRequest.getRemoteAddr(); // IP-based
        String urlPath = httpRequest.getRequestURI();

        rateLimitService.checkRateLimit(sessionId, urlPath,
                rateLimited.maxHits(),
                rateLimited.durationMinutes());

        return joinPoint.proceed();
    }
}
