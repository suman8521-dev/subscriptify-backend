package com.suman.backend.tanent;

import com.suman.backend.common.UUIDGeneratorService;
import com.suman.backend.entity.Role;
import com.suman.backend.entity.Tenant;
import com.suman.backend.entity.User;
import com.suman.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final UUIDGeneratorService uuidGeneratorService;

    private String generateId(){
        return uuidGeneratorService.generateUUID(1);
    }
    public EmployeeResponse createEmployee(
            EmployeeRequest request,
            User adminUser) {

        //Only ADMIN allowed
        if (adminUser.getRole() != Role.ROLE_ADMIN) {
            throw new AccessDeniedException("Only admin can create employee");
        }

        //Tenant must exist
        Tenant tenant = tenantRepository.findById(request.getTenantId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Tenant not found"));

        //Tenant must belong to admin
        if (!tenant.getOwner().getId().equals(adminUser.getId())) {
            throw new AccessDeniedException(
                    "You do not own this tenant");
        }

        userRepository.findByEmail(request.getEmail())
                .ifPresent(u -> {
                    throw new IllegalStateException("Email already exists");
                });

        User employee = User.builder()
                .id(generateId())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .tenant(tenant)
                .enabled(true)
                .accountNonLocked(true)
                .build();

        userRepository.save(employee);

        return EmployeeResponse.builder()
                .userId(employee.getId())
                .name(employee.getFirstName() + " " + employee.getLastName())
                .email(employee.getEmail())
                .role(employee.getRole().name())
                .tenantId(tenant.getTenantId())
                .firmName(tenant.getFirmName())
                .build();

    }

}
