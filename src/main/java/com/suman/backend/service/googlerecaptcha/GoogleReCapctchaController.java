package com.suman.backend.service.googlerecaptcha;

import com.suman.backend.common.CustomMessage;
import com.suman.backend.response.ServiceResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/verification")
public class GoogleReCapctchaController {
    private final GoogleReCaptchaService googleReCaptchaService;

    public GoogleReCapctchaController(GoogleReCaptchaService googleReCaptchaService) {
        this.googleReCaptchaService = googleReCaptchaService;
    }

    @PostMapping("/recaptcha")
    public ResponseEntity<ServiceResponse<Object>> verifyRecaptcha(
            @Valid @RequestBody String recaptchaToken) {
        if (googleReCaptchaService.verifyRecaptcha(recaptchaToken)) {
            ServiceResponse<Object> response =
                    ServiceResponse.builder()
                            .message(CustomMessage.CAPTCHA_SUCCESS.getMessage())
                            .success(true)
                            .build();
            return ResponseEntity.ok().body(response);
        }
        ServiceResponse<Object> response =
                ServiceResponse.builder()
                        .message(CustomMessage.CAPTCHA_FAILED.getMessage())
                        .success(false)
                        .build();
        return ResponseEntity.ok().body(response);
    }
}

