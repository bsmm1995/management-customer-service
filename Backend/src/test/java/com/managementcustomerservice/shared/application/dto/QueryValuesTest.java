package com.managementcustomerservice.shared.application.dto;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;

import com.managementcustomerservice.shared.domain.exception.CommonError;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

class QueryValuesTest {
    @Test
    void searchTextIsNormalized() {
        assertThat(new PageQuery(0, 10, "  Ana   Mora ").text()).isEqualTo("Ana Mora");
        assertThat(new PageQuery(0, 10).text()).isEmpty();
        assertThat(new PageQuery(3, 20).offset()).isEqualTo(60);
    }

    @ParameterizedTest
    @CsvSource({"-1,10", "0,0", "0,101", "1000001,10"})
    void pageStaysWithinLimits(int page, int size) {
        assertRejected(CommonError.VALIDATION_FAILED, () -> new PageQuery(page, size));
    }

    @Test
    void totalPagesAreRoundedUp() {
        assertThat(new PageResult<>(List.of(1), 0, 10, 21).totalPages()).isEqualTo(3);
        assertThat(new PageResult<>(List.of(), 0, 10, 0).totalPages()).isZero();
    }

    @Test
    void rangeMayBeOpenOrOneDayButNeverInverted() {
        var day = LocalDate.of(2030, 1, 1);
        assertThat(new DateRange(day, day).from()).isEqualTo(day);
        assertThat(new DateRange(null, day).from()).isNull();
        assertThat(new DateRange(day, null).to()).isNull();
        assertRejected(CommonError.INVALID_RANGE, () -> new DateRange(day.plusDays(1), day));
    }
}
