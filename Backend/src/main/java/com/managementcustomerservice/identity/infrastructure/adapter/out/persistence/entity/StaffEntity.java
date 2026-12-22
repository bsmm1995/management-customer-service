package com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.entity;

import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.shared.domain.model.Role;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.entity.AuditableEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "staff")
public class StaffEntity extends AuditableEntity {
    private String username;
    private String email;
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    private Role role;
    @Enumerated(EnumType.STRING)
    private AccountStatus status;
    private int failures;
    private Instant lockedUntil;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private StaffEntity approvedBy;
    private Instant approvedAt;
}
