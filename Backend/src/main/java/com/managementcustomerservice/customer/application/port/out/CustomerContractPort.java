package com.managementcustomerservice.customer.application.port.out;

import java.util.UUID;

/**
 * Implemented by the billing module, which owns contracts.
 */
public interface CustomerContractPort {
    boolean hasCurrentContract(UUID customerId);
}
