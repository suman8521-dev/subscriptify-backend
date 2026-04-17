package com.suman.backend.tanent;

import com.suman.backend.entity.User;
import com.suman.backend.mfa.context.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("api/v1/admin/tenant")
@RequiredArgsConstructor
public class TanentController {

    private final TenantService tenantService;

    @PostMapping
    public ResponseEntity<TenantResponse> createTenant(
            @Valid @RequestBody TenantCreateRequest request,
            @CurrentUser User adminUser) {

        return ResponseEntity.ok(
                tenantService.createTenant(request, adminUser));
    }

    @GetMapping
    public ResponseEntity<List<TenantResponse>> getMyTenants(
            @CurrentUser User adminUser) {

        return ResponseEntity.ok(
                tenantService.getMyTenants(adminUser));
    }

}
