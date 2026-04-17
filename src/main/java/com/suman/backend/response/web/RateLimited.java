package com.suman.backend.response.web;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimited {
    int maxHits() default 5;
    int durationMinutes() default 2;
}
