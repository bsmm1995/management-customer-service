package com.managementcustomerservice.queue.application.port.out;

import java.util.UUID;

/**
 * Implemented by the billing module, which owns contracts.
 */
public interface TicketContractPort {
    boolean hasCurrentContract(UUID customerId);
}
