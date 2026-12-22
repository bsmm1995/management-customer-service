package com.managementcustomerservice.queue.application.dto.query;

import com.managementcustomerservice.shared.domain.model.Role;

import java.util.UUID;

/**
 * Caller of the ticket list. The role decides which tickets are visible.
 */
public record TicketViewer(UUID accountId, Role role) {
}
