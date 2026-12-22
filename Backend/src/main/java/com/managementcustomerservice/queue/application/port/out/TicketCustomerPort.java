package com.managementcustomerservice.queue.application.port.out;

import java.util.Optional;
import java.util.UUID;

/**
 * Implemented by the customer module.
 */
public interface TicketCustomerPort {
    /**
     * Holds the customer until the transaction ends.
     */
    void requireActive(UUID customerId);

    Optional<UUID> findIdByAccount(UUID accountId);
}
