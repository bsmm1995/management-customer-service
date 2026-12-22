package com.managementcustomerservice.queue.application.port.out;

/**
 * Implemented by the billing module, which owns contracts.
 */
public interface TicketContractPort {
    boolean hasCurrentContract(long customerId);
}
