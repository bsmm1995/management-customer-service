package com.managementcustomerservice.billing.domain.exception;

import com.managementcustomerservice.shared.domain.exception.ErrorCode;
import com.managementcustomerservice.shared.domain.exception.ErrorKind;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum BillingError implements ErrorCode {
    SAME_SERVICE(ErrorKind.CONFLICT, "Select a different service plan."),
    SAME_PAYMENT_METHOD(ErrorKind.CONFLICT, "Select a different payment method."),
    CONTRACT_NOT_CURRENT(ErrorKind.CONFLICT, "The contract is no longer current."),
    CATALOG_IN_USE(ErrorKind.CONFLICT, "A current contract uses this record."),
    AMOUNT_MISMATCH(ErrorKind.UNPROCESSABLE, "The amount must cover whole months of the agreed price."),
    INVALID_END_DATE(ErrorKind.UNPROCESSABLE, "The end date must be after today.");

    private final ErrorKind kind;
    private final String message;
}
