package com.managementcustomerservice.shared.application.dto;

import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;

import java.time.LocalDate;

/**
 * Inclusive range. A missing limit leaves that side open.
 */
public record DateRange(LocalDate from, LocalDate to) {
    public DateRange {
        BusinessException.require(from == null || to == null || !from.isAfter(to), CommonError.INVALID_RANGE);
    }
}
