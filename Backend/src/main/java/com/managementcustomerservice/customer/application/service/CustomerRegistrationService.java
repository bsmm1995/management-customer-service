package com.managementcustomerservice.customer.application.service;

import com.managementcustomerservice.customer.application.dto.command.RegisterCustomerCommand;
import com.managementcustomerservice.customer.application.port.in.CustomerRegistrationUseCase;
import com.managementcustomerservice.customer.application.port.out.CustomerRepositoryPort;
import com.managementcustomerservice.customer.domain.model.Customer;
import com.managementcustomerservice.identity.application.port.in.CustomerAccountUseCase;
import com.managementcustomerservice.queue.application.port.in.TicketIssuanceUseCase;
import com.managementcustomerservice.queue.domain.model.TicketType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class CustomerRegistrationService implements CustomerRegistrationUseCase {
    private final CustomerRepositoryPort customers;
    private final CustomerAccountUseCase accounts;
    private final TicketIssuanceUseCase tickets;

    @Override
    @Transactional
    public UUID register(RegisterCustomerCommand command) {
        var details = command.details();
        UUID account = accounts.open(command.username(), details.email(), command.password());
        UUID id = customers.save(Customer.register(details, account));
        tickets.issue(id, TicketType.SUBSCRIPTION);
        return id;
    }
}
