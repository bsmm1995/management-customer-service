package com.managementcustomerservice.identity.application.port.out;

/**
 * Implemented by the queue module, which owns tickets and register assignments.
 */
public interface CashierWorkPort {
    boolean hasOpenTickets(long cashierId);

    void releaseAssignments(long cashierId);
}
