package com.suman.backend.tanent;

import com.suman.backend.common.UUIDGeneratorService;
import com.suman.backend.entity.Role;
import com.suman.backend.entity.Tenant;
import com.suman.backend.entity.User;
import com.suman.backend.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class TenantService {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UUIDGeneratorService uuidGeneratorService;

   private String generateId(){
       return uuidGeneratorService.generateUUID(1);
   }


    public TenantService(TenantRepository tenantRepository,
                         UserRepository userRepository,
                         PasswordEncoder passwordEncoder, UUIDGeneratorService uuidGeneratorService) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.uuidGeneratorService = uuidGeneratorService;
    }

    public TenantResponse createTenant(TenantCreateRequest request, User adminUser) {

        //Role check
        if (adminUser.getRole() != Role.ROLE_ADMIN) {
            throw new AccessDeniedException("Only admin can create tenant");
        }

        // FRN uniqueness check
        if (tenantRepository.existsByFirmRegistrationNumber(
                request.getFirmRegistrationNumber())) {
            throw new IllegalStateException("Firm already registered");
        }

        String TanentId=uuidGeneratorService.generateUUID(1);
        //Create tenant
        Tenant tenant = Tenant.builder()
                .tenantId(TanentId)
                .firmName(request.getFirmName())
                .firmRegistrationNumber(request.getFirmRegistrationNumber())
                .gstNumber(request.getGstNumber())
                .panNumber(request.getPanNumber())
                .firmType(request.getFirmType())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .owner(adminUser) //ADMIN OWNS TENANT
                .active(true)
                .build();

        Tenant st=tenantRepository.save(tenant);
        adminUser.setTenant(st);

        return TenantResponse.builder()
                .tenantId(tenant.getTenantId())
                .firmName(tenant.getFirmName())
                .firmRegistrationNumber(tenant.getFirmRegistrationNumber())
                .firmType(tenant.getFirmType())
                .active(tenant.isActive())
                .build();
    }


    public List<TenantResponse> getMyTenants(User adminUser) {

        if (adminUser.getRole() != Role.ROLE_ADMIN) {
            throw new AccessDeniedException("Only admin can view tenants");
        }

        return tenantRepository.findByOwnerId(adminUser.getId())
                .stream()
                .map(t -> TenantResponse.builder()
                        .tenantId(t.getTenantId())
                        .firmName(t.getFirmName())
                        .firmRegistrationNumber(t.getFirmRegistrationNumber())
                        .firmType(t.getFirmType())
                        .active(t.isActive())
                        .build())
                .toList();
    }


    public Tenant findByIdOrThrow(String tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found for id: " + tenantId));
    }
}
