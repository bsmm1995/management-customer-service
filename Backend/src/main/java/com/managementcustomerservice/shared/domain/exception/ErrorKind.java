package com.managementcustomerservice.shared.domain.exception;

/**
 * Nature of a business failure. Each inbound adapter translates it to its own protocol.
 */
public enum ErrorKind {
    INVALID, UNAUTHENTICATED, FORBIDDEN, NOT_FOUND, CONFLICT, UNPROCESSABLE
}
