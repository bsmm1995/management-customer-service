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
    private static final UUID CASHIER = UUID.randomUUID();
    private static final UUID OTHER_CASHIER = UUID.randomUUID();
    private static final UUID SESSION = UUID.randomUUID();

    private static CashRegister register(UUID... cashiers) {
        return CashRegister.builder().id(UUID.randomUUID()).name("A01").cashierIds(List.of(cashiers)).build();
    }

    // Requests bring their own instance, so the rules must compare values and not references.
    private static UUID sameValue(UUID id) {
        return UUID.fromString(id.toString());
    }

    @Test
    void holdsTwoDifferentCashiers() {
        var register = CashRegister.named("A01");
        register.assign(CASHIER);
        assertRejected(QueueError.CASHIER_ALREADY_ASSIGNED, () -> register.assign(CASHIER));
        register.assign(OTHER_CASHIER);
        assertThat(register.getCashierIds()).containsExactly(CASHIER, OTHER_CASHIER);
        assertRejected(QueueError.CASH_REGISTER_CAPACITY_EXCEEDED, () -> register.assign(UUID.randomUUID()));
    }

    @Test
    void onlyAnAssignedCashierOpensAFreeRegister() {
        assertRejected(QueueError.CASHIER_NOT_ASSIGNED, () -> register(CASHIER).open(SESSION, OTHER_CASHIER, null, null));
        assertRejected(QueueError.CASH_REGISTER_ALREADY_IN_USE, () -> register(CASHIER, OTHER_CASHIER).open(SESSION, CASHIER, OTHER_CASHIER, null));
        assertRejected(QueueError.CASH_REGISTER_ALREADY_IN_USE, () -> register(CASHIER, OTHER_CASHIER).open(SESSION, CASHIER, null, OTHER_CASHIER));
        var register = register(CASHIER);
        register.open(SESSION, CASHIER, null, null);
        assertThat(register.getSessionId()).isEqualTo(SESSION);
    }

    @Test
    void cashierRecoversTheRegisterAfterANewLogin() {
        var register = register(CASHIER);
        register.open(SESSION, sameValue(CASHIER), CASHIER, CASHIER);
        assertThat(register.getSessionId()).isEqualTo(SESSION);
    }

    @Test
    void closesOnlyFromItsSessionAndWithoutService() {
        var register = register(CASHIER);
        assertRejected(QueueError.CASH_REGISTER_NOT_OPEN, () -> register.close(SESSION, false));
        register.open(SESSION, CASHIER, null, null);
        assertRejected(QueueError.CASH_REGISTER_NOT_OPEN, () -> register.close(UUID.randomUUID(), false));
        assertRejected(QueueError.SERVICE_IN_PROGRESS, () -> register.close(SESSION, true));
        register.close(SESSION, false);
        assertThat(register.getSessionId()).isNull();
    }

    @Test
    void workingCashierCannotBeReleased() {
        assertRejected(QueueError.CASHIER_NOT_ASSIGNED, () -> register(CASHIER).release(OTHER_CASHIER, null, null));
        assertRejected(QueueError.CASH_REGISTER_ALREADY_IN_USE, () -> register(CASHIER).release(sameValue(CASHIER), CASHIER, null));
        assertRejected(QueueError.CASH_REGISTER_ALREADY_IN_USE, () -> register(CASHIER).release(sameValue(CASHIER), null, CASHIER));
        var register = register(CASHIER, OTHER_CASHIER);
        register.release(sameValue(CASHIER), OTHER_CASHIER, OTHER_CASHIER);
        assertThat(register.getCashierIds()).containsExactly(OTHER_CASHIER);
    }

    @Test
    void registerInUseCannotRetire() {
        assertRejected(QueueError.CASH_REGISTER_ALREADY_IN_USE, () -> register(CASHIER).ensureCanRetire(CASHIER, false));
        assertRejected(CommonError.OPEN_TICKETS, () -> register(CASHIER).ensureCanRetire(null, true));
        var register = register(CASHIER);
        register.open(SESSION, CASHIER, null, null);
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
