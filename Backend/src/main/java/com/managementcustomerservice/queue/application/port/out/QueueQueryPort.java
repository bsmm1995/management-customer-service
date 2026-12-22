package com.managementcustomerservice.queue.application.port.out;

import com.managementcustomerservice.queue.application.dto.query.TicketViewer;
import com.managementcustomerservice.queue.application.dto.view.CashRegisterView;
import com.managementcustomerservice.queue.application.dto.view.TicketView;
import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.UUID;

public interface QueueQueryPort {
    PageResult<CashRegisterView> findRegisters(PageQuery query, UUID accountId, UUID sessionId);

    PageResult<TicketView> findTickets(PageQuery query, TicketViewer viewer, TicketStatus status);
}
