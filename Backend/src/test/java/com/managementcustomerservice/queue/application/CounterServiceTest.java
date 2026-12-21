package com.managementcustomerservice.queue.application;

import com.managementcustomerservice.queue.application.port.ActivityReport;
import com.managementcustomerservice.queue.application.port.Counters;
import com.managementcustomerservice.queue.application.port.RegisterRepository;
import com.managementcustomerservice.queue.domain.QueueError;
import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.domain.CommonError;
import com.managementcustomerservice.shared.domain.Role;
import com.managementcustomerservice.shared.application.port.CurrentActor;
import com.managementcustomerservice.shared.domain.Problem;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CounterServiceTest {
    private final Counters counters = mock(Counters.class);
    private final RegisterRepository registers = mock(RegisterRepository.class);
    private final CurrentActor actor = mock(CurrentActor.class);
    private final CounterService service = new CounterService(counters, registers, mock(ActivityReport.class), actor);

    @Test
    void customerRequestUsesAuthenticatedAccount() {
        when(actor.id()).thenReturn(7L);
        when(counters.customer(7)).thenReturn(12L);
        when(counters.issue(12, TicketType.PAYMENT)).thenReturn(55L);
        assertEquals(55, service.requestTicket(TicketType.PAYMENT));
        verify(actor).require(Role.CUSTOMER);
    }

    @Test
    void cashierActionsUseSameSession() {
        var session = UUID.randomUUID();
        when(actor.id()).thenReturn(7L);
        when(actor.session()).thenReturn(session);
        service.openRegister(1);
        service.startTicket(2);
        service.closeRegister(1);
        verify(actor, times(3)).require(Role.CASHIER);
        verify(counters).open(1, 7, session);
        verify(counters).start(2, 7, session);
        verify(counters).close(1, session);
    }

    @Test
    void routingRecordsResponsibleManager() {
        when(actor.id()).thenReturn(7L);
        service.routeTicket(1, 2, 3);
        verify(actor).require(Role.MANAGER);
        verify(counters).route(1, 2, 3, 7);
    }

    @Test
    void unauthorizedAssignmentNeverReachesRepository() {
        doThrow(new Problem(CommonError.ACCESS_DENIED)).when(actor).require(Role.MANAGER);
        assertThrows(Problem.class, () -> service.assign(1, 2));
        verifyNoInteractions(counters);
    }

    @Test
    void registerIsVacatedBeforeRetirement() {
        doThrow(new Problem(QueueError.OPEN_TICKETS)).when(counters).vacate(1);
        assertThrows(Problem.class, () -> service.deleteRegister(1));
        verify(actor).require(Role.ADMIN);
        verifyNoInteractions(registers);
        service.deleteRegister(2);
        verify(registers).retire(2);
    }
}
