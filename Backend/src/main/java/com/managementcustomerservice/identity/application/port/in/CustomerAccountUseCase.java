package com.managementcustomerservice.identity.application.port.in;

/**
 * Account operations offered to the customer module.
 */
public interface CustomerAccountUseCase {
    long open(String username, String email, String password);

    void changeAccess(long id, boolean allowed);

    void retire(long id);
}
