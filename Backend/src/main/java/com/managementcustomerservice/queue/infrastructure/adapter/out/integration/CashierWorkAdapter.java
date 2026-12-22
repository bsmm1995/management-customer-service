package com.managementcustomerservice.queue.infrastructure.adapter.out.integration;

import com.managementcustomerservice.identity.application.port.out.CashierWorkPort;
import com.managementcustomerservice.queue.application.port.out.CashRegisterRepositoryPort;
import com.managementcustomerservice.queue.application.port.out.TicketRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Answers the identity module about the work of a cashier.
 */
@Component
@RequiredArgsConstructor
class CashierWorkAdapter implements CashierWorkPort {
    private final TicketRepositoryPort tickets;
    private final CashRegisterRepositoryPort registers;

    @Override
    public boolean hasOpenTickets(UUID cashierId) {
        return tickets.hasOpenTicketsForCashier(cashierId);
    }

    @Override
    public void releaseAssignments(UUID cashierId) {
        registers.releaseCashier(cashierId);
    }
}
