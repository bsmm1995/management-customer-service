package com.managementcustomerservice.queue.application.service;

import com.managementcustomerservice.identity.application.port.in.StaffDirectoryUseCase;
import com.managementcustomerservice.queue.application.dto.query.TicketViewer;
import com.managementcustomerservice.queue.application.dto.view.TicketView;
import com.managementcustomerservice.queue.application.port.in.TicketCompletionUseCase;
import com.managementcustomerservice.queue.application.port.in.TicketIssuanceUseCase;
import com.managementcustomerservice.queue.application.port.in.TicketUseCase;
import com.managementcustomerservice.queue.application.port.out.CashRegisterRepositoryPort;
import com.managementcustomerservice.queue.application.port.out.QueueQueryPort;
import com.managementcustomerservice.queue.application.port.out.TicketCustomerPort;
import com.managementcustomerservice.queue.application.port.out.TicketRepositoryPort;
import com.managementcustomerservice.queue.domain.exception.QueueError;
import com.managementcustomerservice.queue.domain.model.CashRegister;
import com.managementcustomerservice.queue.domain.model.Ticket;
import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.queue.domain.model.TicketType;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class TicketService implements TicketUseCase, TicketCompletionUseCase {
    private final TicketRepositoryPort tickets;
    private final CashRegisterRepositoryPort registers;
    private final QueueQueryPort queries;
    private final TicketIssuanceUseCase issuance;
    private final TicketCustomerPort customers;
    private final StaffDirectoryUseCase staff;
    private final CurrentUserPort currentUser;
    private final Clock clock;

    @Override
    public UUID createAtCounter(UUID customerId, TicketType type) {
        currentUser.requireAnyRole(Role.CASHIER);
        return issuance.issue(customerId, type);
    }

    @Override
    public UUID requestOwn(TicketType type) {
        currentUser.requireAnyRole(Role.CUSTOMER);
        UUID customer = customers.findIdByAccount(currentUser.id()).orElseThrow(BusinessException::notFound);
        return issuance.issue(customer, type);
    }

    @Override
    public void assign(UUID id, UUID registerId, UUID cashierId) {
        currentUser.requireAnyRole(Role.MANAGER);
        staff.requireActiveCashier(cashierId);
        var register = registers.findForUpdate(registerId).orElseThrow(BusinessException::notFound);
        var ticket = find(id);
        ticket.assign(register, cashierId, currentUser.id());
        tickets.save(ticket);
    }

    @Override
    public void start(UUID id) {
        currentUser.requireAnyRole(Role.CASHIER);
        var register = findOpenRegister();
        var ticket = find(id);
        ticket.start(register.getId(), currentUser.id());
        BusinessException.require(tickets.findServingCashier(register.getId()).isEmpty(), QueueError.SERVICE_IN_PROGRESS);
        tickets.save(ticket);
    }

    @Override
    public void complete(UUID ticketId, TicketType operation, UUID customerId) {
        currentUser.requireAnyRole(Role.CASHIER);
        var register = findOpenRegister();
        var ticket = find(ticketId);
        ticket.complete(operation, customerId, register.getId(), currentUser.id(), clock.instant());
        tickets.save(ticket);
    }

    @Override
    public void cancel(UUID id) {
        currentUser.requireAnyRole(Role.MANAGER);
        find(id).requireWaiting();
        tickets.retire(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<TicketView> list(PageQuery query, TicketStatus status) {
        return queries.findTickets(query, new TicketViewer(currentUser.id(), currentUser.role()), status);
    }

    private Ticket find(UUID id) {
        return tickets.findForUpdate(id).orElseThrow(BusinessException::notFound);
    }

    private CashRegister findOpenRegister() {
        return registers.findBySessionForUpdate(currentUser.sessionId())
            .orElseThrow(() -> new BusinessException(QueueError.CASH_REGISTER_NOT_OPEN));
    }
}
