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
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class TicketIssuanceService implements TicketIssuanceUseCase {
    private final TicketRepositoryPort tickets;
    private final TicketCustomerPort customers;
    private final TicketContractPort contracts;
    private final Clock clock;

    @Override
    public UUID issue(UUID customerId, TicketType type) {
        customers.requireActive(customerId);
        BusinessException.require(!type.requiresContract() || contracts.hasCurrentContract(customerId),
            QueueError.CONTRACT_REQUIRED);
        var today = LocalDate.now(clock);
        String code = tickets.nextCode(type, today)
            .orElseThrow(() -> new BusinessException(QueueError.DAILY_TICKETS_EXHAUSTED));
        return tickets.save(Ticket.issue(customerId, type, code, today));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasOpenTickets(UUID customerId) {
        return tickets.hasOpenTicketsForCustomer(customerId);
    }
}
