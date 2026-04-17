package com.suman.backend.service.loginhistory;

import com.suman.backend.entity.LoginHistory;
import com.suman.backend.entity.User;
import com.suman.backend.mfa.context.CurrentUser;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
public class AuditController {

    private final LoginHistoryService loginHistoryService;

    public AuditController(LoginHistoryService loginHistoryService) {
        this.loginHistoryService = loginHistoryService;
    }

    // Get full login history
    @GetMapping("/login-history")
    public ResponseEntity<List<LoginHistory>> getLoginHistory(@CurrentUser User user) {
        return ResponseEntity.ok(loginHistoryService.getLoginHistory(user.getId()));
    }
}
