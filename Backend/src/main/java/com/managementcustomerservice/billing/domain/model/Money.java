package com.managementcustomerservice.billing.domain.model;

import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Amount in USD.
 */
public record Money(BigDecimal amount) {
    private static final int DECIMALS = 2;
    private static final BigDecimal MAXIMUM = new BigDecimal("9999999.99");

    public Money {
        boolean valid = amount != null && amount.signum() > 0 && amount.compareTo(MAXIMUM) <= 0
            && amount.stripTrailingZeros().scale() <= DECIMALS;
        BusinessException.require(valid, CommonError.VALIDATION_FAILED);
        amount = amount.setScale(DECIMALS, RoundingMode.UNNECESSARY);
    }

    public boolean isMultipleOf(Money unit) {
        return amount.remainder(unit.amount).signum() == 0;
    }
}
