package com.managementcustomerservice.queue.adapter;

import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.adapter.Database;
import com.managementcustomerservice.shared.domain.Problem;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PostgresCountersTest {
    private final Database db = mock(Database.class);
    private final PostgresCounters counters = new PostgresCounters(db);

    @Test
    void capacityConflictFollowsRegisterLock() {
        var error = assertThrows(Problem.class, () -> counters.assign(1, 2));
        assertEquals("CASH_REGISTER_CAPACITY_EXCEEDED", error.code());
        var order = inOrder(db);
        order.verify(db).one(contains("for update"), eq(1L));
        order.verify(db).update(contains("insert into assignments"), eq(1L), eq(2L), eq(1L));
    }

    @Test
    void activeServicePreventsClosingRegister() {
        when(db.exists(contains("IN_PROGRESS"), eq(1L))).thenReturn(true);
        var error = assertThrows(Problem.class, () -> counters.close(1, UUID.randomUUID()));
        assertEquals("SERVICE_IN_PROGRESS", error.code());
        verify(db, never()).change(anyString(), any(Object[].class));
    }

    @Test
    void paymentWithoutContractDoesNotAllocateNumber() {
        var error = assertThrows(Problem.class, () -> counters.issue(1, TicketType.PAYMENT));
        assertEquals("CONTRACT_REQUIRED", error.code());
        verify(db, never()).number(anyString(), any(Object[].class));
    }

    @Test
    void firstSubscriptionCanBeIssuedWithoutContract() {
        when(db.number(contains("next_ticket"), eq("PS"), eq(1L), eq("SUBSCRIPTION"))).thenReturn(9L);
        assertEquals(9, counters.issue(1, TicketType.SUBSCRIPTION));
    }

    @Test
    void occupiedRegisterRejectsNewSession() {
        var error = assertThrows(Problem.class, () -> counters.open(1, 2, UUID.randomUUID()));
        assertEquals("CASH_REGISTER_ALREADY_IN_USE", error.code());
    }
}
