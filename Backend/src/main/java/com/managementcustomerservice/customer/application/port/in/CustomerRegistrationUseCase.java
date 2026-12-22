package com.managementcustomerservice.customer.application.port.in;

import com.managementcustomerservice.customer.application.dto.command.RegisterCustomerCommand;

public interface CustomerRegistrationUseCase {
    /**
     * Creates the login, the customer and the mandatory subscription ticket, or none of them.
     */
    long register(RegisterCustomerCommand command);
}
