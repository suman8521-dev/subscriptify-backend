package com.suman.backend.tanent;

import com.suman.backend.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface TenantRepository extends JpaRepository<Tenant, String> {

    boolean existsByFirmRegistrationNumber(String firmRegistrationNumber);

    List<Tenant> findByOwnerId(String ownerId);
}
