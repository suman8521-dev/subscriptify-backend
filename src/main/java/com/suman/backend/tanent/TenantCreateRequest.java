package com.suman.backend.tanent;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TenantCreateRequest {

    @NotBlank
    private String firmName;

    @NotBlank
    private String firmRegistrationNumber; // FRN

    private String gstNumber;
    private String panNumber;

    @NotBlank
    private String firmType; // PROPRIETORSHIP, PARTNERSHIP, LLP

    private String address;
    private String city;
    private String state;
    private String pincode;
}
