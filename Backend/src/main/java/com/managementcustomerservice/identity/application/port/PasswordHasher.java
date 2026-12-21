package com.managementcustomerservice.identity.application.port;

public interface PasswordHasher {
    String hash(String password);

    /**
     * Takes the same time for a null hash so that callers cannot reveal unknown accounts.
     */
    boolean matches(String password, String hash);
}
