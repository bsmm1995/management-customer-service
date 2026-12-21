package com.managementcustomerservice.shared.domain.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

/**
 * Errors raised by more than one module.
 */
@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum CommonError implements ErrorCode {
    VALIDATION_FAILED(ErrorKind.INVALID, "Check the submitted fields."),
    INVALID_RANGE(ErrorKind.INVALID, "The start date must not be after the end date."),
    UNAUTHORIZED(ErrorKind.UNAUTHENTICATED, "Authentication is required."),
    ACCESS_DENIED(ErrorKind.FORBIDDEN, "Access denied."),
    RESOURCE_NOT_FOUND(ErrorKind.NOT_FOUND, "Resource not found."),
    CONFLICT(ErrorKind.CONFLICT, "The resource already exists or changed state."),
    OPEN_TICKETS(ErrorKind.CONFLICT, "There are unfinished tickets."),
    ACTIVE_CONTRACT(ErrorKind.CONFLICT, "The customer has a current contract.");

    private final ErrorKind kind;
    private final String message;
}
