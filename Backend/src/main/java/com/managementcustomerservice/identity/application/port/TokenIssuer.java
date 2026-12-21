package com.managementcustomerservice.identity.application.port;

import com.managementcustomerservice.shared.domain.Role;

import java.time.Instant;
import java.util.UUID;

public interface TokenIssuer {
    String issue(long user, Role role, UUID session, Instant issued, Instant expiry);
}
