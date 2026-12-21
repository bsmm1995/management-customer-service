package com.managementcustomerservice.identity.adapter.outbound.persistence;

import com.managementcustomerservice.identity.domain.AccountStatus;
import com.managementcustomerservice.identity.domain.LoginAttempts;
import com.managementcustomerservice.shared.adapter.outbound.persistence.AuditableEntity;
import com.managementcustomerservice.shared.domain.Role;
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
class StaffEntity extends AuditableEntity {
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

    LoginAttempts getAttempts() {
        return new LoginAttempts(failures, lockedUntil);
    }

    void setAttempts(LoginAttempts attempts) {
        failures = attempts.failures();
        lockedUntil = attempts.lockedUntil();
    }

    void approve(StaffEntity approver) {
        status = AccountStatus.ACTIVE;
        approvedBy = approver;
        approvedAt = Instant.now();
    }
}
