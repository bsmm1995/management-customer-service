package com.managementcustomerservice.queue.application.service;

import com.managementcustomerservice.queue.application.port.in.TicketIssuanceUseCase;
import com.managementcustomerservice.queue.application.port.out.TicketContractPort;
import com.managementcustomerservice.queue.application.port.out.TicketCustomerPort;
import com.managementcustomerservice.queue.application.port.out.TicketRepositoryPort;
import com.managementcustomerservice.queue.domain.exception.QueueError;
import com.managementcustomerservice.queue.domain.model.Ticket;
import com.managementcustomerservice.queue.domain.model.TicketType;
import com.managementcustomerservice.shared.domain.exception.BusinessException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

@Service
@Transactional
@RequiredArgsConstructor
class TicketIssuanceService implements TicketIssuanceUseCase {
    private final TicketRepositoryPort tickets;
    private final TicketCustomerPort customers;
    private final TicketContractPort contracts;
    private final Clock clock;

    @Override
    public long issue(long customerId, TicketType type) {
        customers.requireActive(customerId);
        BusinessException.require(!type.requiresContract() || contracts.hasCurrentContract(customerId),
            QueueError.CONTRACT_REQUIRED);
        var today = LocalDate.now(clock);
        return tickets.save(Ticket.issue(customerId, type, tickets.nextCode(type, today), today));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasOpenTickets(long customerId) {
        return tickets.hasOpenTicketsForCustomer(customerId);
    }
}
