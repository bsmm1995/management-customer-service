package com.managementcustomerservice.identity.application.port.out;

public interface PasswordResetNotifierPort {
    /**
     * Delivery happens after the transaction commits and never delays the caller.
     */
    void sendResetLink(String email, String token);
}
