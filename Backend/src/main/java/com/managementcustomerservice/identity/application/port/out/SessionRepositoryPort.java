package com.managementcustomerservice.identity.application.port.out;

import com.managementcustomerservice.identity.domain.model.Session;
import com.managementcustomerservice.shared.domain.model.Role;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface SessionRepositoryPort {
    void open(Session session);

    void close(UUID id);

    void closeAll(UUID accountId);

    boolean isActive(UUID id, UUID accountId, Role role, Instant now);

    Optional<Session> findBySecretDigest(String digest);

    Optional<UUID> findOwner(UUID id, Instant now);
}
