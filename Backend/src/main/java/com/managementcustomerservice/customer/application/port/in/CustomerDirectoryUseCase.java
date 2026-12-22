package com.managementcustomerservice.customer.application.port.in;

import java.util.Optional;
import java.util.UUID;

/**
 * Customer facts offered to other modules.
 */
public interface CustomerDirectoryUseCase {
    /**
     * Holds the customer until the transaction ends, so it cannot be deactivated or retired meanwhile.
     */
    void requireActive(UUID customerId);

    Optional<UUID> findIdByAccount(UUID accountId);
}
