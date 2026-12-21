package com.managementcustomerservice.queue.domain;

import com.managementcustomerservice.shared.domain.Problem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.*;

class TicketRulesTest {
    @Test
    void firstTicketIsSubscription() {
        assertThat(TicketType.SUBSCRIPTION.prefix(false)).isEqualTo("CS");
        assertThat(TicketType.PAYMENT.prefix(true)).isEqualTo("PS");
    }

    @ParameterizedTest
    @EnumSource(value=TicketType.class, names="SUBSCRIPTION", mode=EnumSource.Mode.EXCLUDE)
    void otherOperationsRequireAContract(TicketType type) {
        assertThatThrownBy(() -> type.prefix(false)).isInstanceOf(Problem.class);
        assertThat(type.prefix(true)).matches("[A-Z]{2}");
    }
}
