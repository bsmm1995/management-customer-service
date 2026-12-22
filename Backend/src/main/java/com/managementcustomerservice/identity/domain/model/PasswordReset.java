package com.managementcustomerservice.identity.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Only the digest is kept, so reading the table does not reveal a usable link.
 */
public record PasswordReset(String digest, UUID accountId, Instant expiresAt) {
    private static final Duration LIFETIME = Duration.ofMinutes(15);
    private static final Duration COOLDOWN = Duration.ofMinutes(1);

    public static PasswordReset issue(String digest, UUID accountId, Instant now) {
        return new PasswordReset(digest, accountId, now.plus(LIFETIME));
    }

    public boolean isValid(Instant now) {
        return expiresAt.isAfter(now);
    }

    public boolean blocksNewRequest(Instant now) {
        return expiresAt.minus(LIFETIME).plus(COOLDOWN).isAfter(now);
    }
}
