package com.managementcustomerservice.queue.domain.model;

/**
 * Session of a register as seen by the caller. PREVIOUS belongs to an earlier login of the same cashier.
 */
public enum RegisterOccupancy {
    AVAILABLE, CURRENT, PREVIOUS, OCCUPIED
}
