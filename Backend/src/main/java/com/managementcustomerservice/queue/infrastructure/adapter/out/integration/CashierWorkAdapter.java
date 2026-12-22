package com.managementcustomerservice.queue.infrastructure.adapter.out.integration;

import com.managementcustomerservice.identity.application.port.out.CashierWorkPort;
import com.managementcustomerservice.queue.application.port.out.CashRegisterRepositoryPort;
import com.managementcustomerservice.queue.application.port.out.TicketRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Answers the identity module about the work of a cashier.
 */
@Component
@RequiredArgsConstructor
class CashierWorkAdapter implements CashierWorkPort {
    private final TicketRepositoryPort tickets;
    private final CashRegisterRepositoryPort registers;

    @Override
    public boolean hasOpenTickets(long cashierId) {
        return tickets.hasOpenTicketsForCashier(cashierId);
    }

    @Override
    public void releaseAssignments(long cashierId) {
        registers.releaseCashier(cashierId);
    }
}
