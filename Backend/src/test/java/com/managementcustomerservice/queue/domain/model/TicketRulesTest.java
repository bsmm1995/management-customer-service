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

class TicketRulesTest {
    private static final Instant NOW = Instant.parse("2030-01-01T10:00:00Z");
    private static final CashRegister REGISTER = CashRegister.builder().id(3L).name("A01").cashierIds(List.of(7L)).build();

    private static Ticket waiting() {
        return Ticket.issue(1, TicketType.PAYMENT, "PS0001", LocalDate.of(2030, 1, 1));
    }

    private static Ticket started() {
        var ticket = waiting();
        ticket.assign(REGISTER, 7, 9);
        ticket.start(3, 7);
        return ticket;
    }

    @Test
    void assignmentNeedsAWaitingTicketAndAnAssignedCashier() {
        assertRejected(QueueError.CASHIER_NOT_ASSIGNED, () -> waiting().assign(REGISTER, 8, 9));
        assertRejected(QueueError.TICKET_NOT_WAITING, () -> started().assign(REGISTER, 7, 9));
        var ticket = waiting();
        ticket.assign(REGISTER, 7, 9);
        assertThat(ticket).extracting(Ticket::getRegisterId, Ticket::getCashierId, Ticket::getManagerId)
            .containsExactly(3L, 7L, 9L);
    }

    @Test
    void startsOnlyAtItsRegisterWithItsCashier() {
        assertRejected(QueueError.TICKET_MISMATCH, () -> waiting().start(3, 7));
        var ticket = waiting();
        ticket.assign(REGISTER, 7, 9);
        assertRejected(QueueError.TICKET_MISMATCH, () -> ticket.start(4, 7));
        assertRejected(QueueError.TICKET_MISMATCH, () -> ticket.start(3, 8));
        ticket.start(3, 7);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
        assertRejected(QueueError.TICKET_NOT_WAITING, () -> ticket.start(3, 7));
    }

    @Test
    void completesOnlyTheMatchingOperation() {
        assertRejected(QueueError.TICKET_MISMATCH, () -> waiting().complete(TicketType.PAYMENT, 1, 3, 7, NOW));
        assertRejected(QueueError.TICKET_MISMATCH, () -> started().complete(TicketType.CHANGE_PLAN, 1, 3, 7, NOW));
        assertRejected(QueueError.TICKET_MISMATCH, () -> started().complete(TicketType.PAYMENT, 2, 3, 7, NOW));
        assertRejected(QueueError.TICKET_MISMATCH, () -> started().complete(TicketType.PAYMENT, 1, 4, 7, NOW));
        assertRejected(QueueError.TICKET_MISMATCH, () -> started().complete(TicketType.PAYMENT, 1, 3, 8, NOW));
        var ticket = started();
        ticket.complete(TicketType.PAYMENT, 1, 3, 7, NOW);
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
