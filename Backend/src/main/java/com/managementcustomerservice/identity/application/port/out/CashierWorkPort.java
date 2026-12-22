package com.managementcustomerservice.identity.application.port.out;

import java.util.UUID;

/**
 * Implemented by the queue module, which owns tickets and register assignments.
 */
public interface CashierWorkPort {
    boolean hasOpenTickets(UUID cashierId);

    void releaseAssignments(UUID cashierId);
}
