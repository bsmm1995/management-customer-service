package com.managementcustomerservice.identity.domain.model;

import java.time.Duration;
import java.time.Instant;

/**
 * Five consecutive failures lock the account for ten minutes.
 */
public record LoginAttempts(int failures, Instant lockedUntil) {
    public static final LoginAttempts NONE = new LoginAttempts(0, null);
    private static final int LIMIT = 5;
    private static final Duration LOCK = Duration.ofMinutes(10);

    public LoginAttempts fail(Instant now) {
        int next = failures + 1;
        return next < LIMIT ? new LoginAttempts(next, null) : new LoginAttempts(0, now.plus(LOCK));
    }

    public boolean isLocked(Instant now) {
        return lockedUntil != null && lockedUntil.isAfter(now);
    }
}
