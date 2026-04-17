package com.suman.backend.entity;

import jakarta.persistence.*;

import lombok.*;

import java.util.Date;
import java.util.List;
@Entity
@Table(
        name = "tenant",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "firmRegistrationNumber")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tenant {
    @Id
    private String tenantId;

    @Column(nullable = false, length = 150)
    private String firmName;

    @Column(nullable = false, length = 50)
    private String firmRegistrationNumber; // ICAI FRN

    private String gstNumber;
    private String panNumber;

    @Column(nullable = false)
    private String firmType;

    /**
     * Admin who owns this tenant
     * Admin can own multiple tenants
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private User owner; // ADMIN

    private String address;
    private String city;
    private String state;
    private String pincode;

    private boolean active = true;

    /**
     * Employees working under this tenant
     * Admin is NOT included here (admin.tenant = null)
     */

    @OneToMany(mappedBy = "tenant", fetch = FetchType.LAZY)
    private List<User> employees;

    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = new Date();
        updatedAt = new Date();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = new Date();
    }
}
