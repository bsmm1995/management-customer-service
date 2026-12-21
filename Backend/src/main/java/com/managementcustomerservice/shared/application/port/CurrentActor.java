package com.managementcustomerservice.shared.application.port;

import com.managementcustomerservice.shared.domain.Role;

import java.util.UUID;

public interface CurrentActor {
    /**
     * Audit identifier for operations without an authenticated account.
     */
    long SYSTEM = 0;

    UUID session();

    long id();

    Role role();

    void require(Role... roles);

    void audit(long user);
}
