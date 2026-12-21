package com.managementcustomerservice.identity.application;

import com.managementcustomerservice.identity.domain.AccountStatus;
import com.managementcustomerservice.shared.domain.Role;

import java.time.Instant;

/**
 * The approver is null while the request is pending.
 */
public record UserView(Long id, String username, String email, Role role, AccountStatus status,
                       String approvedBy, Instant approvedAt) {
}
