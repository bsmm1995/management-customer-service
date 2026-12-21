package com.managementcustomerservice.queue.application.service;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.managementcustomerservice.identity.application.port.in.StaffDirectoryUseCase;
import com.managementcustomerservice.queue.application.port.out.CashRegisterRepositoryPort;
import com.managementcustomerservice.queue.application.port.out.QueueQueryPort;
import com.managementcustomerservice.queue.application.port.out.TicketRepositoryPort;
import com.managementcustomerservice.queue.domain.exception.QueueError;
import com.managementcustomerservice.queue.domain.model.CashRegister;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class CashRegisterServiceTest {
    private static final UUID SESSION = UUID.randomUUID();
    @Mock
    private CashRegisterRepositoryPort registers;
    @Mock
    private TicketRepositoryPort tickets;
    @Mock
    private QueueQueryPort queries;
    @Mock
    private StaffDirectoryUseCase staff;
    @Mock
    private CurrentUserPort currentUser;
    @InjectMocks
    private CashRegisterService service;

    private CashRegister stored(UUID session) {
        var register = CashRegister.builder().id(3L).name("A01").sessionId(session).cashierIds(List.of(7L, 8L)).build();
        when(registers.findForUpdate(3)).thenReturn(Optional.of(register));
        return register;
    }

    @Test
    void expiredSessionLeavesTheRegisterFree() {
        var register = stored(UUID.randomUUID());
        when(staff.findSessionOwner(any())).thenReturn(Optional.empty());
        when(currentUser.sessionId()).thenReturn(SESSION);
        when(currentUser.id()).thenReturn(7L);
        service.open(3);
        assertThat(register.getSessionId()).isEqualTo(SESSION);
    }

    @Test
    void liveSessionOfAnotherCashierKeepsTheRegister() {
        stored(SESSION);
        when(staff.findSessionOwner(SESSION)).thenReturn(Optional.of(8L));
        when(currentUser.id()).thenReturn(7L);
        when(currentUser.sessionId()).thenReturn(UUID.randomUUID());
        assertRejected(QueueError.CASH_REGISTER_ALREADY_IN_USE, () -> service.open(3));
        verify(registers, never()).save(any());
    }

    @Test
    void retiringEmptiesTheRegister() {
        var register = stored(null);
        service.retire(3);
        assertThat(register.getCashierIds()).isEmpty();
        verify(registers).save(register);
        verify(registers).retire(3);
    }

    @Test
    void assignmentVerifiesTheCashierFirst() {
        doThrow(new BusinessException(CommonError.RESOURCE_NOT_FOUND)).when(staff).requireActiveCashier(9);
        assertRejected(CommonError.RESOURCE_NOT_FOUND, () -> service.assignCashier(3, 9));
        verifyNoInteractions(registers);
    }
}
