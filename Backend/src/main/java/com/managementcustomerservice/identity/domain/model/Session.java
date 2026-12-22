package com.managementcustomerservice.identity.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * The secret that restores a session is never stored. Only its digest is, so reading the table does not open sessions.
 */
public record Session(UUID id, UUID accountId, String secretDigest, Instant expiresAt) {
    public static final Duration LIFETIME = Duration.ofMinutes(30);

    public static Session open(UUID accountId, String secretDigest, Instant now) {
        return new Session(UUID.randomUUID(), accountId, secretDigest, now.plus(LIFETIME));
    }

    public boolean isValid(Instant now) {
        return expiresAt.isAfter(now);
    }
}
