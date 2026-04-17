package com.suman.backend.service.googlerecaptcha;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class GoogleReCaptchaService {

    @Value("${app.recaptcha.secretKey}")
    private String secret;

    @Value("${app.recaptcha.verifyUrl}")
    private String verifyUrl;

    @Autowired
    private final RestTemplate restTemplate;

    public GoogleReCaptchaService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public boolean verifyRecaptcha(String token) {
        Map<String, String> urlParams = new HashMap<>();
        urlParams.put("response", token.replace("\"", ""));
        urlParams.put("secret", secret);

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(verifyUrl);
        for (Map.Entry<String, String> entry : urlParams.entrySet()) {
            builder.queryParam(entry.getKey(), entry.getValue());
        }
        String url = builder.toUriString();
        ResponseEntity<GoogleReCaptcha> response =
                restTemplate.postForEntity(url, null, GoogleReCaptcha.class);
        GoogleReCaptcha recaptchaResponse = response.getBody();
        return recaptchaResponse.isSuccess();
    }
}
