package com.managementcustomerservice.queue.domain.exception;

import com.managementcustomerservice.shared.domain.exception.ErrorCode;
import com.managementcustomerservice.shared.domain.exception.ErrorKind;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum QueueError implements ErrorCode {
    CASH_REGISTER_CAPACITY_EXCEEDED("The register already has two cashiers."),
    CASH_REGISTER_ALREADY_IN_USE("The register is in use."),
    CASH_REGISTER_NOT_OPEN("Open the register first."),
    CASHIER_ALREADY_ASSIGNED("The cashier is already assigned to this register."),
    CASHIER_NOT_ASSIGNED("The cashier is not assigned to this register."),
    SERVICE_IN_PROGRESS("Finish the current service first."),
    CONTRACT_REQUIRED("The customer needs a current contract."),
    DAILY_TICKETS_EXHAUSTED("There are no more tickets of this type for today."),
    TICKET_NOT_WAITING("The ticket is no longer waiting."),
    TICKET_MISMATCH("The ticket does not match this operation.");

    private final String message;

    @Override
    public ErrorKind kind() {
        return ErrorKind.CONFLICT;
    }
}
