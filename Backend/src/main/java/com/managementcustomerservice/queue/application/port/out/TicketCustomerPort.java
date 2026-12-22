package com.managementcustomerservice.queue.application.port.out;

import java.util.Optional;

/**
 * Implemented by the customer module.
 */
public interface TicketCustomerPort {
    /**
     * Holds the customer until the transaction ends.
     */
    void requireActive(long customerId);

    Optional<Long> findIdByAccount(long accountId);
}
