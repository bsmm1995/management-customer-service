package com.managementcustomerservice.shared.domain;

import java.io.Serializable;

/**
 * Catalog entry that binds a stable code to its HTTP status and public message.
 */
public interface ErrorCode extends Serializable {
    String name();

    int status();

    String message();
}
