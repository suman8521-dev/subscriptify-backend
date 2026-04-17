package com.suman.backend.service.googlerecaptcha;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoogleReCaptcha {
    private boolean success;
    private String challenge_ts;
    private String hostname;
}
