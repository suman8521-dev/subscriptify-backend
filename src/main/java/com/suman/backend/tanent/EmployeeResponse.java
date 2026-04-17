package com.suman.backend.tanent;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EmployeeResponse {
    private String userId;
    private String name;
    private String email;
    private String role;
    private String tenantId;
    private String firmName;
}
