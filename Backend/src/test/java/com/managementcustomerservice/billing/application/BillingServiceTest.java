package com.managementcustomerservice.billing.application;

import com.managementcustomerservice.billing.domain.Agreement;
import com.managementcustomerservice.shared.adapter.Actor;
import com.managementcustomerservice.shared.domain.Problem;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BillingServiceTest {
    private final Ledger ledger = mock(Ledger.class);
    private final Actor actor = mock(Actor.class);
    private final BillingService service = new BillingService(ledger, actor);
    private final LocalDate end = LocalDate.of(2099, 1, 1);
    private final UUID session = UUID.randomUUID();

    @BeforeEach
    void setup() {
        when(actor.id()).thenReturn(7L);
        when(actor.session()).thenReturn(session);
        when(ledger.current(1)).thenReturn(new Agreement(2, 3, 4, end));
    }

    @Test
    void renewalPreservesEndDateAndLinksPreviousAgreement() {
        var replacement = new Agreement(2, 5, 4, end);
        when(ledger.create(replacement, 1L)).thenReturn(9L);
        assertEquals(9, service.changePlan(1, 8, 5));
        var order = inOrder(actor, ledger);
        order.verify(actor).require("CASHIER");
        order.verify(ledger).complete(8, "CHANGE_PLAN", 2, 7, session);
        order.verify(ledger).replace(1);
        order.verify(ledger).create(replacement, 1L);
    }

    @Test
    void invalidSubscriptionDoesNotConsumeTicket() {
        assertEquals(422, assertThrows(Problem.class,
            () -> service.subscribe(8, 2, 3, 4, LocalDate.EPOCH)).status());
        verifyNoInteractions(ledger);
    }

    @Test
    void mismatchedTicketStopsPayment() {
        doThrow(new Problem(409, "TICKET_MISMATCH")).when(ledger).complete(8, "PAYMENT", 2, 7, session);
        assertThrows(Problem.class, () -> service.pay(1, 8, BigDecimal.TEN));
        verify(ledger, never()).record(anyLong(), anyLong(), any());
    }

    @Test
    void archiveRequiresAdministrator() {
        doThrow(new Problem(403, "ACCESS_DENIED")).when(actor).require("ADMIN");
        assertThrows(Problem.class, () -> service.archive(1));
        verifyNoInteractions(ledger);
    }
}
