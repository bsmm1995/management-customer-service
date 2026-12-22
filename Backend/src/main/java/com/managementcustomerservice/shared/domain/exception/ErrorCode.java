package com.managementcustomerservice.shared.domain.exception;

import java.io.Serializable;

/**
 * Clients rely on the name, so renaming a constant breaks the contract.
 */
public interface ErrorCode extends Serializable {
    String name();

    ErrorKind kind();

    String message();
}
