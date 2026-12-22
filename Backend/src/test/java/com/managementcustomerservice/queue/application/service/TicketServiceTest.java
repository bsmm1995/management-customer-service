package com.managementcustomerservice.queue.application.service;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.managementcustomerservice.identity.application.port.in.StaffDirectoryUseCase;
import com.managementcustomerservice.queue.application.port.out.CashRegisterRepositoryPort;
import com.managementcustomerservice.queue.application.port.out.QueueQueryPort;
import com.managementcustomerservice.queue.application.port.out.TicketContractPort;
import com.managementcustomerservice.queue.application.port.out.TicketCustomerPort;
import com.managementcustomerservice.queue.application.port.out.TicketRepositoryPort;
import com.managementcustomerservice.queue.domain.exception.QueueError;
import com.managementcustomerservice.queue.domain.model.CashRegister;
import com.managementcustomerservice.queue.domain.model.Ticket;
import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.queue.domain.model.TicketType;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {
    private static final UUID REGISTER_ID = UUID.randomUUID();
    private static final UUID CASHIER = UUID.randomUUID();
    private static final UUID CUSTOMER = UUID.randomUUID();
    private static final UUID TICKET = UUID.randomUUID();
    private static final UUID ACCOUNT = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2030-01-01T03:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneId.of("America/Guayaquil"));
    private static final UUID SESSION = UUID.randomUUID();
    private static final CashRegister REGISTER = CashRegister.builder().id(REGISTER_ID).cashierIds(List.of(CASHIER)).build();
    @Mock
    private TicketRepositoryPort tickets;
    @Mock
    private CashRegisterRepositoryPort registers;
    @Mock
    private QueueQueryPort queries;
    @Mock
    private TicketCustomerPort customers;
    @Mock
    private TicketContractPort contracts;
    @Mock
    private StaffDirectoryUseCase staff;
    @Mock
    private CurrentUserPort currentUser;
    private TicketService service;

    @BeforeEach
    void createService() {
        var issuance = new TicketIssuanceService(tickets, customers, contracts, CLOCK);
        service = new TicketService(tickets, registers, queries, issuance, customers, staff, currentUser, CLOCK);
    }

    private static Ticket ticket(TicketStatus status) {
        return Ticket.builder().id(TICKET).customerId(CUSTOMER).type(TicketType.PAYMENT).status(status).registerId(REGISTER_ID).cashierId(CASHIER).build();
    }

    private void openRegister() {
        when(currentUser.sessionId()).thenReturn(SESSION);
        when(registers.findBySessionForUpdate(SESSION)).thenReturn(Optional.of(REGISTER));
        when(currentUser.id()).thenReturn(CASHIER);
    }

    @Test
    void ticketsUseTheEcuadorianDay() {
        when(tickets.nextCode(TicketType.SUBSCRIPTION, LocalDate.of(2029, 12, 31))).thenReturn(Optional.of("CS0001"));
        when(tickets.save(any())).thenReturn(TICKET);
        assertThat(service.createAtCounter(CUSTOMER, TicketType.SUBSCRIPTION)).isEqualTo(TICKET);
        verify(customers).requireActive(CUSTOMER);
    }

    @Test
    void exhaustedCounterHasItsOwnError() {
        when(tickets.nextCode(any(), any())).thenReturn(Optional.empty());
        assertRejected(QueueError.DAILY_TICKETS_EXHAUSTED, () -> service.createAtCounter(CUSTOMER, TicketType.SUBSCRIPTION));
        verify(tickets, never()).save(any());
    }

    @Test
    void operationsNeedAContract() {
        assertRejected(QueueError.CONTRACT_REQUIRED, () -> service.createAtCounter(CUSTOMER, TicketType.PAYMENT));
        verifyNoInteractions(tickets);
    }

    @Test
    void customerCanOnlyRequestForTheirOwnRecord() {
        when(currentUser.id()).thenReturn(ACCOUNT);
        when(customers.findIdByAccount(ACCOUNT)).thenReturn(Optional.of(CUSTOMER));
        when(tickets.nextCode(any(), any())).thenReturn(Optional.of("CS0001"));
        service.requestOwn(TicketType.SUBSCRIPTION);
        verify(customers).requireActive(CUSTOMER);
    }

    @Test
    void oneServiceAtATime() {
        openRegister();
        when(tickets.findForUpdate(TICKET)).thenReturn(Optional.of(ticket(TicketStatus.WAITING)));
        when(tickets.findServingCashier(REGISTER_ID)).thenReturn(Optional.of(CASHIER));
        assertRejected(QueueError.SERVICE_IN_PROGRESS, () -> service.start(TICKET));
        verify(tickets, never()).save(any());
    }

    @Test
    void startNeedsAnOpenRegister() {
        when(currentUser.sessionId()).thenReturn(SESSION);
        when(registers.findBySessionForUpdate(SESSION)).thenReturn(Optional.empty());
        assertRejected(QueueError.CASH_REGISTER_NOT_OPEN, () -> service.start(TICKET));
    }

    @Test
    void completionIsPersisted() {
        openRegister();
        var ticket = ticket(TicketStatus.IN_PROGRESS);
        when(tickets.findForUpdate(TICKET)).thenReturn(Optional.of(ticket));
        service.complete(TICKET, TicketType.PAYMENT, CUSTOMER);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.COMPLETED);
        verify(tickets).save(ticket);
    }

    @Test
    void onlyWaitingTicketsAreCancelled() {
        when(tickets.findForUpdate(TICKET)).thenReturn(Optional.of(ticket(TicketStatus.IN_PROGRESS)))
            .thenReturn(Optional.of(ticket(TicketStatus.WAITING)));
        assertRejected(QueueError.TICKET_NOT_WAITING, () -> service.cancel(TICKET));
        service.cancel(TICKET);
        verify(tickets).retire(TICKET);
    }
}
