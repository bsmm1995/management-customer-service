package com.managementcustomerservice.identity.application.port.out;

import com.managementcustomerservice.shared.domain.model.Role;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface SessionRepositoryPort {
    void open(UUID id, long accountId, Instant expiresAt);

    void close(UUID id);

    void closeAll(long accountId);

    boolean isActive(UUID id, long accountId, Role role, Instant now);

    Optional<Long> findOwner(UUID id, Instant now);
}
