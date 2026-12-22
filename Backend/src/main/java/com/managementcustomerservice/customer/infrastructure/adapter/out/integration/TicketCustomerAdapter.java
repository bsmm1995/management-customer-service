package com.managementcustomerservice.customer.infrastructure.adapter.out.integration;

import com.managementcustomerservice.customer.application.port.in.CustomerDirectoryUseCase;
import com.managementcustomerservice.queue.application.port.out.TicketCustomerPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Answers the queue module, which must not depend on this one because registration issues tickets.
 */
@Component
@RequiredArgsConstructor
class TicketCustomerAdapter implements TicketCustomerPort {
    private final CustomerDirectoryUseCase customers;

    @Override
    public void requireActive(UUID customerId) {
        customers.requireActive(customerId);
    }

    @Override
    public Optional<UUID> findIdByAccount(UUID accountId) {
        return customers.findIdByAccount(accountId);
    }
}
