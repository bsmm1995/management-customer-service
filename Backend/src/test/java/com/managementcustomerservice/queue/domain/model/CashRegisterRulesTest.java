package com.managementcustomerservice.queue.domain.model;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.managementcustomerservice.queue.domain.exception.QueueError;
import com.managementcustomerservice.shared.domain.exception.CommonError;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

class CashRegisterRulesTest {
    private static final UUID SESSION = UUID.randomUUID();

    private static CashRegister register(Long... cashiers) {
        return CashRegister.builder().id(1L).name("A01").cashierIds(List.of(cashiers)).build();
    }

    @Test
    void holdsTwoDifferentCashiers() {
        var register = CashRegister.named("A01");
        register.assign(1);
        assertRejected(QueueError.CASHIER_ALREADY_ASSIGNED, () -> register.assign(1));
        register.assign(2);
        assertThat(register.getCashierIds()).containsExactly(1L, 2L);
        assertRejected(QueueError.CASH_REGISTER_CAPACITY_EXCEEDED, () -> register.assign(3));
    }

    @Test
    void onlyAnAssignedCashierOpensAFreeRegister() {
        assertRejected(QueueError.CASHIER_NOT_ASSIGNED, () -> register(1L).open(SESSION, 2, null, null));
        assertRejected(QueueError.CASH_REGISTER_ALREADY_IN_USE, () -> register(1L, 2L).open(SESSION, 1, 2L, null));
        assertRejected(QueueError.CASH_REGISTER_ALREADY_IN_USE, () -> register(1L, 2L).open(SESSION, 1, null, 2L));
        var register = register(1L);
        register.open(SESSION, 1, null, null);
        assertThat(register.getSessionId()).isEqualTo(SESSION);
    }

    @Test
    void cashierRecoversTheRegisterAfterANewLogin() {
        var register = register(1L);
        register.open(SESSION, 1, 1L, 1L);
        assertThat(register.getSessionId()).isEqualTo(SESSION);
    }

    @Test
    void closesOnlyFromItsSessionAndWithoutService() {
        var register = register(1L);
        assertRejected(QueueError.CASH_REGISTER_NOT_OPEN, () -> register.close(SESSION, false));
        register.open(SESSION, 1, null, null);
        assertRejected(QueueError.CASH_REGISTER_NOT_OPEN, () -> register.close(UUID.randomUUID(), false));
        assertRejected(QueueError.SERVICE_IN_PROGRESS, () -> register.close(SESSION, true));
        register.close(SESSION, false);
        assertThat(register.getSessionId()).isNull();
    }

    @Test
    void workingCashierCannotBeReleased() {
        assertRejected(QueueError.CASHIER_NOT_ASSIGNED, () -> register(1L).release(2, null, null));
        assertRejected(QueueError.CASH_REGISTER_ALREADY_IN_USE, () -> register(1L).release(1, 1L, null));
        assertRejected(QueueError.CASH_REGISTER_ALREADY_IN_USE, () -> register(1L).release(1, null, 1L));
        var register = register(1L, 2L);
        register.release(1, 2L, 2L);
        assertThat(register.getCashierIds()).containsExactly(2L);
    }

    @Test
    void registerInUseCannotRetire() {
        assertRejected(QueueError.CASH_REGISTER_ALREADY_IN_USE, () -> register(1L).ensureCanRetire(1L, false));
        assertRejected(CommonError.OPEN_TICKETS, () -> register(1L).ensureCanRetire(null, true));
        var register = register(1L);
        register.open(SESSION, 1, null, null);
        assertThatCode(() -> register.ensureCanRetire(null, false)).doesNotThrowAnyException();
        register.vacate();
        assertThat(register.getCashierIds()).isEmpty();
        assertThat(register.getSessionId()).isNull();
    }

    @Test
    void nameCanChange() {
        var register = register();
        register.rename("B02");
        assertThat(register.getName()).isEqualTo("B02");
    }
}
