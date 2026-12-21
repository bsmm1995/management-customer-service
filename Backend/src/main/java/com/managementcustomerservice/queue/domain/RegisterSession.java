package com.managementcustomerservice.queue.domain;

/**
 * Session of a register as seen by the caller. PREVIOUS belongs to an earlier login of the same cashier.
 */
public enum RegisterSession {
    AVAILABLE, CURRENT, PREVIOUS, OCCUPIED
}
