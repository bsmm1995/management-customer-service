package com.managementcustomerservice.shared.application;

import com.managementcustomerservice.shared.domain.CommonError;
import com.managementcustomerservice.shared.domain.Problem;

import java.time.LocalDate;

/**
 * Inclusive range. A missing limit leaves that side open.
 */
public record DateRange(LocalDate from, LocalDate to) {
    public DateRange {
        if (from != null && to != null && from.isAfter(to)) throw new Problem(CommonError.INVALID_RANGE);
    }
}
