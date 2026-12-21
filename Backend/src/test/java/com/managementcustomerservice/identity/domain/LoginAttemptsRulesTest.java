package com.managementcustomerservice.identity.domain;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class LoginAttemptsRulesTest {
    private static final Instant NOW = Instant.parse("2030-01-01T00:00:00Z");

    @Test
    void failuresAccumulateUntilTheLimit() {
        assertEquals(new LoginAttempts(4, null), new LoginAttempts(3, null).fail(NOW));
        assertEquals(new LoginAttempts(0, NOW.plus(Duration.ofMinutes(10))), new LoginAttempts(4, null).fail(NOW));
    }

    @Test
    void lockEndsAtItsDeadline() {
        assertFalse(LoginAttempts.NONE.isLocked(NOW));
        assertTrue(new LoginAttempts(0, NOW.plusSeconds(1)).isLocked(NOW));
        assertFalse(new LoginAttempts(0, NOW).isLocked(NOW));
    }
}
