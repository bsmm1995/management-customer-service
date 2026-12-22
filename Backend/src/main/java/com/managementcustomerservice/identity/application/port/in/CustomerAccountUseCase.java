package com.managementcustomerservice.identity.application.port.in;

import java.util.UUID;

/**
 * Account operations offered to the customer module.
 */
public interface CustomerAccountUseCase {
    UUID open(String username, String email, String password);

    /**
     * Keeps the recovery address equal to the contact address of the customer.
     */
    void changeEmail(UUID id, String email);

    void changeAccess(UUID id, boolean allowed);

    void retire(UUID id);
}
