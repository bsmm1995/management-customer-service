package com.managementcustomerservice.queue.application.port.out;

import com.managementcustomerservice.queue.domain.model.Ticket;
import com.managementcustomerservice.queue.domain.model.TicketType;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface TicketRepositoryPort {
    Optional<Ticket> findForUpdate(UUID id);

    /**
     * Each prefix restarts at one every business day and runs out after 9,999.
     */
    Optional<String> nextCode(TicketType type, LocalDate businessDay);

    UUID save(Ticket ticket);

    void retire(UUID id);

    /**
     * Cashier serving at the register, if any.
     */
    Optional<UUID> findServingCashier(UUID registerId);

    boolean hasOpenTicketsForCustomer(UUID customerId);

    boolean hasOpenTicketsForCashier(UUID cashierId);

    boolean hasOpenTicketsForRegister(UUID registerId);
}
