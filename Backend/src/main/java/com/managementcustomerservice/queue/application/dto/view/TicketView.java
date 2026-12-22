package com.managementcustomerservice.queue.application.dto.view;

import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.queue.domain.model.TicketType;

import java.util.UUID;

public record TicketView(UUID id, UUID customerId, String customerName, String code, TicketType type,
                         TicketStatus status, UUID registerId, String registerName, UUID cashierId,
                         String cashierName) {
}
