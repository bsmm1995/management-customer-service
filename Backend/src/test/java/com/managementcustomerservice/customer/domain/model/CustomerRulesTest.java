package com.managementcustomerservice.customer.domain.model;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.managementcustomerservice.shared.domain.exception.CommonError;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class CustomerRulesTest {
    private static final CustomerDetails DETAILS = new CustomerDetails("Ana", "Mora", "0912345678", "ana@example.org",
        "0991234567", "Sample street and number 10", "Next to the sample park");

    @Test
    void newCustomerIsActive() {
        assertThat(Customer.register(DETAILS, null)).satisfies(customer -> {
            assertThat(customer.isActive()).isTrue();
            assertThat(customer.hasAccount()).isFalse();
            assertThat(customer.getDetails()).isEqualTo(DETAILS);
        });
        assertThat(Customer.register(DETAILS, UUID.randomUUID()).hasAccount()).isTrue();
    }

    @Test
    void openTicketsPreventDeactivationButNotActivation() {
        var customer = Customer.register(DETAILS, null);
        assertRejected(CommonError.OPEN_TICKETS, () -> customer.changeStatus(CustomerStatus.INACTIVE, true));
        customer.changeStatus(CustomerStatus.INACTIVE, false);
        assertThat(customer.isActive()).isFalse();
        customer.changeStatus(CustomerStatus.ACTIVE, true);
        assertThat(customer.isActive()).isTrue();
    }

    @Test
    void customerWithPendingBusinessCannotRetire() {
        var customer = Customer.register(DETAILS, null);
        assertRejected(CommonError.ACTIVE_CONTRACT, () -> customer.ensureCanRetire(true, false));
        assertRejected(CommonError.OPEN_TICKETS, () -> customer.ensureCanRetire(false, true));
        assertThatCode(() -> customer.ensureCanRetire(false, false)).doesNotThrowAnyException();
    }
}
