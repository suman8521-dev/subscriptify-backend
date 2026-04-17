package com.suman.backend.utills;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

public class LoginUtils {

    private static final Logger log = LoggerFactory.getLogger(LoginUtils.class);

    /**
     * Extracts IP address, device, and location info from the HttpServletRequest
     */
    public static Map<String, String> getLoginInfo(HttpServletRequest request) {
        Map<String, String> loginInfo = new HashMap<>();

        //Get IP Address
        String ipAddress = request.getHeader("X-FORWARDED-FOR");
        if (ipAddress == null || ipAddress.isEmpty()) {
            ipAddress = request.getRemoteAddr();
        }
        loginInfo.put("ipAddress", ipAddress);

        // Get Device / User-Agent
        String device = request.getHeader("User-Agent");
        loginInfo.put("device", device != null ? device : "Unknown");

        //Get Location (optional, via free IP API)
        String location = "Unknown";
        try {
            String url = "https://ipapi.co/" + ipAddress + "/city/";
            String city = new RestTemplate().getForObject(url, String.class);

            if (city != null && !city.isEmpty()) {
                location = city;
            }
        } catch (Exception e) {
            log.warn("Failed to fetch location for IP: {}", ipAddress);
        }
        loginInfo.put("location", location);

        return loginInfo;
    }
}
