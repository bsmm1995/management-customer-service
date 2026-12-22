package com.managementcustomerservice.identity.application.dto.view;

import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.shared.domain.model.Role;

import java.time.Instant;
import java.util.UUID;

/**
 * The approver is null while the request is pending.
 */
public record UserView(UUID id, String username, String email, Role role, AccountStatus status,
                       String approvedBy, Instant approvedAt) {
}
