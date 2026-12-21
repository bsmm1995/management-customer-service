package com.managementcustomerservice.queue.application.port.in;

import com.managementcustomerservice.queue.domain.model.TicketType;

/**
 * Ticket operations offered to the customer module.
 */
public interface TicketIssuanceUseCase {
    long issue(long customerId, TicketType type);

    boolean hasOpenTickets(long customerId);
}
