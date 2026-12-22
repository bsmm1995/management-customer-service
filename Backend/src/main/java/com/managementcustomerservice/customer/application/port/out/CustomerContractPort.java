package com.managementcustomerservice.customer.application.port.out;

/**
 * Implemented by the billing module, which owns contracts.
 */
public interface CustomerContractPort {
    boolean hasCurrentContract(long customerId);
}
