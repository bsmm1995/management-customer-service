package com.managementcustomerservice.queue.application.port.in;

import com.managementcustomerservice.queue.domain.model.TicketType;

import java.util.UUID;

/**
 * Ticket operations offered to the customer module.
 */
public interface TicketIssuanceUseCase {
    UUID issue(UUID customerId, TicketType type);

    boolean hasOpenTickets(UUID customerId);
}
