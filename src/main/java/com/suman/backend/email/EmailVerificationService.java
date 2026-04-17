package com.suman.backend.email;



import com.suman.backend.entity.Subscription;
import org.springframework.stereotype.Service;

import javax.naming.directory.Attributes;
import javax.naming.directory.InitialDirContext;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class EmailVerificationService {

    private static final Pattern EMAIL_REGEX =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private static final List<String> ROLE_PREFIX =
            List.of("admin@", "info@", "support@", "sales@");

    private static final List<String> DISPOSABLE_DOMAINS =
            List.of("mailinator.com", "tempmail.com", "10minutemail.com");

    public EmailVerificationResponse verify(String email, Subscription sub) {

        EmailVerificationResponse res = new EmailVerificationResponse();
        res.setEmail(email);

        boolean valid = EMAIL_REGEX.matcher(email).matches();
        res.setValid(valid);
        if (!valid) return res;

        String domain = email.substring(email.indexOf("@") + 1).toLowerCase();
        res.setDomain(domain);

        // BASIC FEATURES
        if (sub.hasFeature(Feature.EMAIL_ADVANCED)) {
            res.setMxFound(checkMx(domain));
            res.setDisposable(DISPOSABLE_DOMAINS.contains(domain));
        }

        // PREMIUM FEATURES
        if (sub.hasFeature(Feature.EMAIL_RISK_SCORE)) {
            res.setRoleBased(isRoleBased(email));
            res.setRiskScore(calculateRisk(res));
        }

        return res;
    }

    private boolean checkMx(String domain) {
        try {
            InitialDirContext ctx = new InitialDirContext();
            Attributes attrs = ctx.getAttributes("dns:/" + domain, new String[]{"MX"});
            return attrs.get("MX") != null;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isRoleBased(String email) {
        return ROLE_PREFIX.stream()
                .anyMatch(prefix -> email.toLowerCase().startsWith(prefix));
    }

    private int calculateRisk(EmailVerificationResponse res) {
        int risk = 0;
        if (Boolean.TRUE.equals(res.getDisposable())) risk += 40;
        if (Boolean.TRUE.equals(res.getRoleBased())) risk += 20;
        if (Boolean.FALSE.equals(res.getMxFound())) risk += 40;
        return Math.min(risk, 100);
    }
}
