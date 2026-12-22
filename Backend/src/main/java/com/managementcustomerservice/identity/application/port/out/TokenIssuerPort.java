package com.managementcustomerservice.identity.application.port.out;

import com.managementcustomerservice.shared.domain.model.Role;

import java.time.Instant;
import java.util.UUID;

public interface TokenIssuerPort {
    String issue(UUID accountId, Role role, UUID sessionId, Instant issuedAt, Instant expiresAt);
}
