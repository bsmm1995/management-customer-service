package com.managementcustomerservice.queue.application.port.out;

import com.managementcustomerservice.queue.domain.model.Ticket;
import com.managementcustomerservice.queue.domain.model.TicketType;

import java.time.LocalDate;
import java.util.Optional;

public interface TicketRepositoryPort {
    Optional<Ticket> findForUpdate(long id);

    /**
     * Each prefix restarts at one every business day.
     */
    String nextCode(TicketType type, LocalDate businessDay);

    long save(Ticket ticket);

    void retire(long id);

    /**
     * Cashier serving at the register, if any.
     */
    Optional<Long> findServingCashier(long registerId);

    boolean hasOpenTicketsForCustomer(long customerId);

    boolean hasOpenTicketsForCashier(long cashierId);

    boolean hasOpenTicketsForRegister(long registerId);
}
