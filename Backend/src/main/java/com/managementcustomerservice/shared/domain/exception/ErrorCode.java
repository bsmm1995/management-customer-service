package com.managementcustomerservice.shared.domain.exception;

import java.io.Serializable;

/**
 * Catalog entry that binds a stable code to its kind and public message.
 */
public interface ErrorCode extends Serializable {
    String name();

    ErrorKind kind();

    String message();
}
