package com.managementcustomerservice.queue.application;

import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.adapter.Actor;
import com.managementcustomerservice.shared.domain.Problem;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CounterServiceTest {
    private final CounterPort counters = mock(CounterPort.class);
    private final Actor actor = mock(Actor.class);
    private final CounterService service = new CounterService(counters, actor);

    @Test
    void customerRequestUsesAuthenticatedAccount() {
        when(actor.id()).thenReturn(7L);
        when(counters.customer(7)).thenReturn(12L);
        when(counters.issue(12, TicketType.PAYMENT)).thenReturn(55L);
        assertEquals(55, service.requestTicket("PAYMENT"));
        verify(actor).require("CUSTOMER");
    }

    @Test
    void cashierActionsUseSameSession() {
        var session = UUID.randomUUID();
        when(actor.id()).thenReturn(7L);
        when(actor.session()).thenReturn(session);
        service.openRegister(1);
        service.startTicket(2);
        service.closeRegister(1);
        verify(actor, times(3)).require("CASHIER");
        verify(counters).open(1, 7, session);
        verify(counters).start(2, 7, session);
        verify(counters).close(1, session);
    }

    @Test
    void routingRecordsResponsibleManager() {
        when(actor.id()).thenReturn(7L);
        service.routeTicket(1, 2, 3);
        verify(actor).require("MANAGER");
        verify(counters).route(1, 2, 3, 7);
    }

    @Test
    void unauthorizedAssignmentNeverReachesRepository() {
        doThrow(new Problem(403, "ACCESS_DENIED")).when(actor).require("MANAGER");
        assertThrows(Problem.class, () -> service.assign(1, 2));
        verifyNoInteractions(counters);
    }
}
