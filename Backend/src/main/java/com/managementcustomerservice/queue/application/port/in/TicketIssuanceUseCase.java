package com.managementcustomerservice.queue.application.port.in;

import com.managementcustomerservice.queue.domain.model.TicketType;

import java.util.UUID;

/**
 * Shared by registration, the counter and customer requests. Callers check the role.
 */
public interface TicketIssuanceUseCase {
    UUID issue(UUID customerId, TicketType type);

    boolean hasOpenTickets(UUID customerId);
}
