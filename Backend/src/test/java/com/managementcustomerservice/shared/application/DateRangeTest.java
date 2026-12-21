package com.managementcustomerservice.shared.application;

import com.managementcustomerservice.shared.domain.CommonError;
import com.managementcustomerservice.shared.domain.Problem;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class DateRangeTest {
    private static final LocalDate DAY = LocalDate.of(2030, 1, 1);

    @Test
    void onlyInvertedLimitsAreRejected() {
        assertEquals(CommonError.INVALID_RANGE,
            assertThrows(Problem.class, () -> new DateRange(DAY.plusDays(1), DAY)).error());
        assertDoesNotThrow(() -> new DateRange(DAY, DAY));
        assertDoesNotThrow(() -> new DateRange(null, DAY));
        assertDoesNotThrow(() -> new DateRange(DAY, null));
    }
}
