package com.managementcustomerservice.queue.application.dto.view;

import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.queue.domain.model.TicketType;

public record TicketView(long id, long customerId, String customerName, String code, TicketType type,
                         TicketStatus status, Long registerId, String registerName, Long cashierId,
                         String cashierName) {
}
