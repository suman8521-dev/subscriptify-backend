package com.suman.backend.tanent;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TenantResponse {

    private String tenantId;
    private String firmName;
    private String firmRegistrationNumber;
    private String firmType;
    private boolean active;
}
