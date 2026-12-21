package com.managementcustomerservice.identity.application.port;

public interface ResetTokens {
    /**
     * Returns false for unknown accounts and for requests inside the cooldown.
     */
    boolean store(String token, String email);

    void discard(String token);

    boolean consume(String token, String passwordHash);
}
