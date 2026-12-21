package com.managementcustomerservice.queue.application.dto;

import com.managementcustomerservice.shared.domain.model.Role;

/**
 * Caller of the ticket list. The role decides which tickets are visible.
 */
public record TicketViewer(long accountId, Role role) {
}
