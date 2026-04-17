package com.suman.backend.controller.disc;

import com.suman.backend.entity.User;
import com.suman.backend.entity.UserDetailsImpl;
import com.suman.backend.mfa.context.SpringSecurityUserContext;
import com.suman.backend.service.JwtService;
import com.suman.backend.tanent.TenantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


@RestController
@RequestMapping("/api/v1/disc")
@Slf4j
public class DiscoveryProxyController {

    private final RestTemplate restTemplate;
    private final JwtService jwtService;
    private final SpringSecurityUserContext userContext;
    private final TenantService tenantService;

    @Value("${dpdp.dataInventory.discEndpoint}")
    private String discoveryBaseUrl;

    public DiscoveryProxyController(
            RestTemplate restTemplate,
            JwtService jwtService,
            SpringSecurityUserContext userContext,
            TenantService tenantService) {

        this.restTemplate = restTemplate;
        this.jwtService = jwtService;
        this.userContext = userContext;
        this.tenantService = tenantService;
    }

    @RequestMapping("/**")
    public ResponseEntity<byte[]> proxy(
            @RequestHeader MultiValueMap<String, String> headers,
            @RequestParam MultiValueMap<String, String> queryParams,
            @RequestBody(required = false) byte[] body,
            HttpMethod method,
            @RequestAttribute(
                    value = "org.springframework.web.servlet.HandlerMapping.pathWithinHandlerMapping",
                    required = false) String fullPath,
            @RequestAttribute(
                    value = "org.springframework.web.servlet.HandlerMapping.bestMatchingPattern",
                    required = false) String pattern
    ) {

        // 🔹 Resolve path suffix
        String suffix =
                (fullPath != null && pattern != null)
                        ? fullPath.replaceFirst(pattern.replace("**", ""), "")
                        : "";

        String targetUrl = discoveryBaseUrl + "/api/v1/" + suffix;

        // 🔐 Get logged-in user
        UserDetailsImpl principal = userContext.getCurrentUser();
        if (principal == null) {
            log.error("No authenticated user in SecurityContext");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = principal.user();

        // 🔹 Extract required data
        String email = user.getEmail();
        String userId = user.getId();
        String tenantId = user.getTenant().getTenantId();

        // 🔹 Validate tenant
        var tenantOpt = tenantService.findByIdOrThrow(tenantId);
        String tenantName = tenantOpt.getFirmName();

        String discoveryJwt =
                jwtService.generateDiscoveryJwt(
                        email, userId, tenantId, tenantName);

        // 🌐 Build target URI with query params
        StringBuilder uriBuilder = new StringBuilder(targetUrl);
        if (!queryParams.isEmpty()) {
            uriBuilder.append("?");
            boolean first = true;
            for (var entry : queryParams.entrySet()) {
                for (String val : entry.getValue()) {
                    if (!first) uriBuilder.append("&");
                    first = false;
                    uriBuilder.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                            .append("=")
                            .append(URLEncoder.encode(val, StandardCharsets.UTF_8));
                }
            }
        }

        // 📤 Outbound headers
        HttpHeaders outboundHeaders = new HttpHeaders();
        outboundHeaders.setBearerAuth(discoveryJwt);
        outboundHeaders.setContentType(MediaType.APPLICATION_JSON);

        RequestEntity<byte[]> requestEntity =
                new RequestEntity<>(
                        body,
                        outboundHeaders,
                        method,
                        URI.create(uriBuilder.toString()));

        try {
            ResponseEntity<byte[]> response =
                    restTemplate.exchange(requestEntity, byte[].class);

            HttpHeaders responseHeaders = new HttpHeaders();
            if (response.getHeaders().getContentType() != null) {
                responseHeaders.setContentType(response.getHeaders().getContentType());
            }

            return new ResponseEntity<>(
                    response.getBody(),
                    responseHeaders,
                    response.getStatusCode());

        } catch (Exception ex) {
            log.error("Error proxying request to discovery service", ex);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }
}
