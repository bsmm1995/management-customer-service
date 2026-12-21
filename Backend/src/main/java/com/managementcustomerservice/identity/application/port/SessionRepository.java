package com.managementcustomerservice.identity.application.port;

import com.managementcustomerservice.shared.domain.Role;

import java.time.Instant;
import java.util.UUID;

public interface SessionRepository {
    void open(UUID session, long user, Instant expiry);

    void close(UUID session);

    boolean isActive(UUID session, long user, Role role);

    /**
     * Ends every session and pending password reset of the account.
     */
    void revokeAccess(long user);
}
