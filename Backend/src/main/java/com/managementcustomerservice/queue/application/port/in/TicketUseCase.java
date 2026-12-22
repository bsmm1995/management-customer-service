package com.managementcustomerservice.queue.application.port.in;

import com.managementcustomerservice.queue.application.dto.view.TicketView;
import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.queue.domain.model.TicketType;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.UUID;

public interface TicketUseCase {
    UUID createAtCounter(UUID customerId, TicketType type);

    UUID requestOwn(TicketType type);

    void assign(UUID id, UUID registerId, UUID cashierId);

    void start(UUID id);

    void cancel(UUID id);

    /**
     * A null status includes every stage.
     */
    PageResult<TicketView> list(PageQuery query, TicketStatus status);
}
