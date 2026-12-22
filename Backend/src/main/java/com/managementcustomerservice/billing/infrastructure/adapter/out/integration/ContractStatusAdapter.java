package com.managementcustomerservice.billing.infrastructure.adapter.out.integration;

import com.managementcustomerservice.billing.application.port.out.ContractRepositoryPort;
import com.managementcustomerservice.customer.application.port.out.CustomerContractPort;
import com.managementcustomerservice.queue.application.port.out.TicketContractPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Answers the customer and queue modules about current contracts.
 */
@Component
@RequiredArgsConstructor
class ContractStatusAdapter implements CustomerContractPort, TicketContractPort {
    private final ContractRepositoryPort contracts;
    private final Clock clock;

    @Override
    public boolean hasCurrentContract(UUID customerId) {
        return contracts.existsCurrentForCustomer(customerId, LocalDate.now(clock));
    }
}
