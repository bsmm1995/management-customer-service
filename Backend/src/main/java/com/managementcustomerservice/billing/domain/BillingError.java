package com.managementcustomerservice.billing.domain;

import com.managementcustomerservice.shared.domain.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum BillingError implements ErrorCode {
    SAME_SERVICE(409, "Select a different service plan."),
    ACTIVE_CONTRACT(409, "The customer has a current contract."),
    CATALOG_IN_USE(409, "A current contract uses this record."),
    INVALID_END_DATE(422, "The end date must be after today.");

    private final int status;
    private final String message;
}
