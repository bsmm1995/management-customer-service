package com.managementcustomerservice.identity.adapter.outbound.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Pbkdf2PasswordHasherTest {
    private final Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();

    @Test
    void acceptsOnlyTheHashedPassword() {
        var hash = hasher.hash("Sample123");
        assertThat(hasher.matches("Sample123", hash)).isTrue();
        assertThat(hasher.matches("Sample124", hash)).isFalse();
        assertThat(hasher.matches("Sample123", null)).isFalse();
    }
}
