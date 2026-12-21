package com.managementcustomerservice.billing.domain;

import com.managementcustomerservice.shared.domain.Problem;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class AgreementRulesTest {
    private final LocalDate end = LocalDate.of(2028, 4, 20);
    private final Agreement original = new Agreement(12, 5, 3, end);

    @Test
    void renewalKeepsOwnerMethodAndExpiry() {
        assertThat(original.replace(6)).isEqualTo(new Agreement(12, 6, 3, end));
    }

    @Test
    void rejectsSamePlan() {
        assertThatThrownBy(() -> original.replace(5)).isInstanceOf(Problem.class).hasMessage("SAME_SERVICE");
    }

    @Test
    void mustEndAfterToday() {
        assertThatThrownBy(() -> original.validateStart(end)).isInstanceOf(Problem.class);
        assertThatCode(() -> original.validateStart(end.minusDays(1))).doesNotThrowAnyException();
    }
}
