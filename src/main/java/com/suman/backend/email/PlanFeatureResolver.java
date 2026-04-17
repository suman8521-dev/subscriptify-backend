package com.suman.backend.email;

import com.suman.backend.common.PlanType;

import java.util.EnumSet;
import java.util.Set;

public class PlanFeatureResolver {

    public static Set<Feature> resolve(PlanType plan) {

        return switch (plan.getTier()) {
            case 0 -> EnumSet.of(Feature.EMAIL_BASIC);

            case 1 -> EnumSet.of(
                    Feature.EMAIL_BASIC,
                    Feature.EMAIL_ADVANCED
            );

            case 2 -> EnumSet.allOf(Feature.class);

            default -> EnumSet.noneOf(Feature.class);
        };
    }


}
