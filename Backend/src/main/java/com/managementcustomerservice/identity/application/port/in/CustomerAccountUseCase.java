package com.managementcustomerservice.identity.application.port.in;

import java.util.UUID;

/**
 * Account operations offered to the customer module.
 */
public interface CustomerAccountUseCase {
    UUID open(String username, String email, String password);

    void changeAccess(UUID id, boolean allowed);

    void retire(UUID id);
}
