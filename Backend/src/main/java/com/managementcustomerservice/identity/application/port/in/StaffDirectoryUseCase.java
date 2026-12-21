package com.managementcustomerservice.identity.application.port.in;

import java.util.Optional;
import java.util.UUID;

/**
 * Staff facts offered to the queue module.
 */
public interface StaffDirectoryUseCase {
    /**
     * Holds the account until the transaction ends, so it cannot be blocked or retired meanwhile.
     */
    void requireActiveCashier(long id);

    Optional<Long> findSessionOwner(UUID sessionId);
}
