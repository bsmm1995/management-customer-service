package com.managementcustomerservice.queue.application.port.in;

import com.managementcustomerservice.queue.domain.model.TicketType;

/**
 * Closes the ticket behind a billing operation, within the caller's transaction.
 */
public interface TicketCompletionUseCase {
    void complete(long ticketId, TicketType operation, long customerId);
}
