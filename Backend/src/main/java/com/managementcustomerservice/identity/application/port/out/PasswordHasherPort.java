package com.managementcustomerservice.identity.application.port.out;

public interface PasswordHasherPort {
    String hash(String password);

    /**
     * Takes the same time for a null hash so that callers cannot reveal unknown accounts.
     */
    boolean matches(String password, String hash);
}
