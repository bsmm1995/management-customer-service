package com.managementcustomerservice.billing.domain;

import com.managementcustomerservice.shared.domain.Problem;

import java.time.LocalDate;

public record Agreement(long customer, long plan, long method, LocalDate endDate) {
    public Agreement replace(long replacement) {
        Problem.require(replacement != plan, BillingError.SAME_SERVICE);
        return new Agreement(customer, replacement, method, endDate);
    }

    public void validateStart(LocalDate today) {
        if (!endDate.isAfter(today)) throw new Problem(BillingError.INVALID_END_DATE);
    }
}
