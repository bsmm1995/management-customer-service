package com.managementcustomerservice.queue.application.port.in;

import com.managementcustomerservice.queue.application.dto.view.TicketView;
import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.queue.domain.model.TicketType;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

public interface TicketUseCase {
    long createAtCounter(long customerId, TicketType type);

    long requestOwn(TicketType type);

    void assign(long id, long registerId, long cashierId);

    void start(long id);

    void cancel(long id);

    /**
     * A null status includes every stage.
     */
    PageResult<TicketView> list(PageQuery query, TicketStatus status);
}
