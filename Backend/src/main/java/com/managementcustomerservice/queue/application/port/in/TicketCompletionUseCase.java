package com.managementcustomerservice.queue.application.port.in;

import com.managementcustomerservice.queue.domain.model.TicketType;

import java.util.UUID;

/**
 * Closes the ticket behind a billing operation, within the caller's transaction.
 */
public interface TicketCompletionUseCase {
    void complete(UUID ticketId, TicketType operation, UUID customerId);
}
