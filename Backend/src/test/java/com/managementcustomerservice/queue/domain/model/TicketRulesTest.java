package com.managementcustomerservice.queue.domain.model;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;

import com.managementcustomerservice.queue.domain.exception.QueueError;
import com.managementcustomerservice.shared.domain.exception.ErrorKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

class TicketRulesTest {
    private static final UUID CUSTOMER = UUID.randomUUID();
    private static final UUID REGISTER_ID = UUID.randomUUID();
    private static final UUID CASHIER = UUID.randomUUID();
    private static final UUID MANAGER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2030-01-01T10:00:00Z");
    private static final CashRegister REGISTER = CashRegister.builder().id(REGISTER_ID).name("A01").cashierIds(List.of(CASHIER)).build();

    private static Ticket waiting() {
        return Ticket.issue(CUSTOMER, TicketType.PAYMENT, "PS0001", LocalDate.of(2030, 1, 1));
    }

    private static Ticket started() {
        var ticket = waiting();
        ticket.assign(REGISTER, CASHIER, MANAGER);
        ticket.start(REGISTER_ID, CASHIER);
        return ticket;
    }

    @Test
    void assignmentNeedsAWaitingTicketAndAnAssignedCashier() {
        assertRejected(QueueError.CASHIER_NOT_ASSIGNED, () -> waiting().assign(REGISTER, OTHER, MANAGER));
        assertRejected(QueueError.TICKET_NOT_WAITING, () -> started().assign(REGISTER, CASHIER, MANAGER));
        var ticket = waiting();
        ticket.assign(REGISTER, CASHIER, MANAGER);
        assertThat(ticket).extracting(Ticket::getRegisterId, Ticket::getCashierId, Ticket::getManagerId)
            .containsExactly(REGISTER_ID, CASHIER, MANAGER);
    }

    @Test
    void startsOnlyAtItsRegisterWithItsCashier() {
        assertRejected(QueueError.TICKET_MISMATCH, () -> waiting().start(REGISTER_ID, CASHIER));
        var ticket = waiting();
        ticket.assign(REGISTER, CASHIER, MANAGER);
        assertRejected(QueueError.TICKET_MISMATCH, () -> ticket.start(OTHER, CASHIER));
        assertRejected(QueueError.TICKET_MISMATCH, () -> ticket.start(REGISTER_ID, OTHER));
        ticket.start(REGISTER_ID, CASHIER);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
        assertRejected(QueueError.TICKET_NOT_WAITING, () -> ticket.start(REGISTER_ID, CASHIER));
    }

    @Test
    void completesOnlyTheMatchingOperation() {
        assertRejected(QueueError.TICKET_MISMATCH, () -> waiting().complete(TicketType.PAYMENT, CUSTOMER, REGISTER_ID, CASHIER, NOW));
        assertRejected(QueueError.TICKET_MISMATCH, () -> started().complete(TicketType.CHANGE_PLAN, CUSTOMER, REGISTER_ID, CASHIER, NOW));
        assertRejected(QueueError.TICKET_MISMATCH, () -> started().complete(TicketType.PAYMENT, OTHER, REGISTER_ID, CASHIER, NOW));
        assertRejected(QueueError.TICKET_MISMATCH, () -> started().complete(TicketType.PAYMENT, CUSTOMER, OTHER, CASHIER, NOW));
        assertRejected(QueueError.TICKET_MISMATCH, () -> started().complete(TicketType.PAYMENT, CUSTOMER, REGISTER_ID, OTHER, NOW));
        var ticket = started();
        // A request brings its own instance of the identifier.
        ticket.complete(TicketType.PAYMENT, UUID.fromString(CUSTOMER.toString()), REGISTER_ID, CASHIER, NOW);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.COMPLETED);
        assertThat(ticket.getCompletedAt()).isEqualTo(NOW);
    }

    @ParameterizedTest
    @CsvSource({"SUBSCRIPTION,CS,false", "PAYMENT,PS,true", "CHANGE_PLAN,CP,true", "CHANGE_METHOD,CM,true", "CANCELLATION,CA,true"})
    void typeDefinesPrefixAndContractNeed(TicketType type, String prefix, boolean contract) {
        assertThat(type.getPrefix()).isEqualTo(prefix);
        assertThat(type.requiresContract()).isEqualTo(contract);
    }

    @Test
    void everyQueueErrorIsAConflict() {
        assertThat(QueueError.values()).extracting(QueueError::kind).containsOnly(ErrorKind.CONFLICT);
    }
}
