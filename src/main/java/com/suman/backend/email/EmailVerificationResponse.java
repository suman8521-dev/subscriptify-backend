package com.suman.backend.email;

import lombok.Data;

@Data
public class EmailVerificationResponse {

    private String email;
    private boolean valid;
    private String domain;

    // BASIC+
    private Boolean mxFound;
    private Boolean disposable;

    // PREMIUM
    private Boolean roleBased;
    private Integer riskScore;
}