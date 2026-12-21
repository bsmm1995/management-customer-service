package com.managementcustomerservice.queue.application;

import com.managementcustomerservice.queue.domain.TicketStatus;
import com.managementcustomerservice.queue.domain.TicketType;

public record TicketView(long id, long customerId, String customerName, String code, TicketType type,
                         TicketStatus status, Long registerId, String registerName, Long cashierId,
                         String cashierName) {
}
