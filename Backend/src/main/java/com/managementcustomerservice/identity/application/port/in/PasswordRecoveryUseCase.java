package com.managementcustomerservice.identity.application.port.in;

public interface PasswordRecoveryUseCase {
    /**
     * Behaves the same for known and unknown addresses.
     */
    void requestReset(String email);

    void reset(String token, String newPassword);
}
