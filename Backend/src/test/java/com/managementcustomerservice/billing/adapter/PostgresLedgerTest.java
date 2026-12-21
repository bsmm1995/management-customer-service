package com.managementcustomerservice.billing.adapter;

import com.managementcustomerservice.billing.domain.Agreement;
import com.managementcustomerservice.shared.adapter.Database;
import com.managementcustomerservice.shared.domain.Problem;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PostgresLedgerTest {
    private final Database db = mock(Database.class);
    private final PostgresLedger ledger = new PostgresLedger(db);
    private final LocalDate end = LocalDate.of(2030, 6, 30);

    @Test
    void readsLockedAgreementWithLocalEndDate() {
        when(db.one(contains("for update"), eq(1L))).thenReturn(Map.of(
            "customer_id", 2L, "service_id", 3L, "method_id", 4L, "end_date", Date.valueOf(end)));
        assertEquals(new Agreement(2, 3, 4, end), ledger.current(1));
    }

    @Test
    void creationDistinguishesSubscriptionFromRenewal() {
        var agreement = new Agreement(2, 3, 4, end);
        ledger.create(agreement, null);
        ledger.create(agreement, 1L);
        verify(db).number(contains("insert into contracts"), eq(2L), eq(3L), eq(4L), eq(end), isNull(), eq("ACTIVE"));
        verify(db).number(contains("insert into contracts"), eq(2L), eq(3L), eq(4L), eq(end), eq(1L), eq("RENEWED"));
    }

    @Test
    void completionLocksRegisterAndRejectsZeroUpdates() {
        var session = UUID.randomUUID();
        var error = assertThrows(Problem.class, () -> ledger.complete(1, "PAYMENT", 2, 3, session));
        assertEquals("TICKET_MISMATCH", error.code());
        var order = inOrder(db);
        order.verify(db).one(contains("for update"), eq(session));
        order.verify(db).update(contains("IN_PROGRESS"), eq(1L), eq("PAYMENT"), eq(2L), eq(3L), eq(session));
    }

    @Test
    void paymentReturnsGeneratedIdentifier() {
        when(db.number(contains("insert into payments"), eq(1L), eq(2L), eq(BigDecimal.TEN))).thenReturn(8L);
        assertEquals(8, ledger.record(1, 2, BigDecimal.TEN));
    }
}
