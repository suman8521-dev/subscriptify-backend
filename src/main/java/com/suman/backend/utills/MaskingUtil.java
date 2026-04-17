package com.suman.backend.utills;

import org.springframework.stereotype.Service;

@Service
public final class MaskingUtil {

    private MaskingUtil() {
        // utility class
    }
    /* ================= EMAIL ================= */
    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }

        String[] parts = email.split("@");
        String local = parts[0];
        String domain = parts[1];

        if (local.length() <= 2) {
            return "*@".concat(domain);
        }

        return local.substring(0, 2)
                + "****@"
                + domain;
    }

    /* ================= PHONE ================= */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 6) {
            return phone;
        }

        return phone.substring(0, 2)
                + "******"
                + phone.substring(phone.length() - 2);
    }

    /* ================= AADHAAR ================= */
    public static String maskAadhaar(String aadhaar) {
        if (aadhaar == null || aadhaar.length() != 12) {
            return aadhaar;
        }

        return "XXXX-XXXX-" + aadhaar.substring(8);
    }

    /* ================= PAN ================= */
    public static String maskPan(String pan) {
        if (pan == null || pan.length() != 10) {
            return pan;
        }

        return pan.substring(0, 3)
                + "XX"
                + pan.substring(5);
    }

    /* ================= NAME ================= */
    public static String maskName(String name) {
        if (name == null || name.isBlank()) {
            return name;
        }

        String[] parts = name.split(" ");
        StringBuilder masked = new StringBuilder();

        for (String part : parts) {
            if (part.length() <= 2) {
                masked.append(part.charAt(0)).append("* ");
            } else {
                masked.append(part.charAt(0))
                        .append("***")
                        .append(part.charAt(part.length() - 1))
                        .append(" ");
            }
        }

        return masked.toString().trim();
    }
}
