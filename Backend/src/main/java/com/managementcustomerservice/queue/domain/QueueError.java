package com.managementcustomerservice.queue.domain;

import com.managementcustomerservice.shared.domain.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum QueueError implements ErrorCode {
    CASH_REGISTER_CAPACITY_EXCEEDED(409, "The register already has two cashiers."),
    CASH_REGISTER_ALREADY_IN_USE(409, "The register is in use."),
    SERVICE_IN_PROGRESS(409, "Finish the current service first."),
    CONTRACT_REQUIRED(409, "The customer needs a current contract."),
    TICKET_MISMATCH(409, "The ticket does not match this operation."),
    OPEN_TICKETS(409, "There are unfinished tickets.");

    private final int status;
    private final String message;
}
