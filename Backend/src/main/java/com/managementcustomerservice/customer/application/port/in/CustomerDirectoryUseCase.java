package com.managementcustomerservice.customer.application.port.in;

import java.util.Optional;

/**
 * Customer facts offered to other modules.
 */
public interface CustomerDirectoryUseCase {
    /**
     * Holds the customer until the transaction ends, so it cannot be deactivated or retired meanwhile.
     */
    void requireActive(long customerId);

    Optional<Long> findIdByAccount(long accountId);
}
