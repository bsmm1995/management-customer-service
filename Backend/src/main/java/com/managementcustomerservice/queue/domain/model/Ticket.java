package com.managementcustomerservice.queue.domain.model;

import com.managementcustomerservice.queue.domain.exception.QueueError;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Getter
@Builder
public class Ticket {
    private final UUID id;
    private final UUID customerId;
    private final String code;
    private final TicketType type;
    private final LocalDate businessDay;
    private TicketStatus status;
    private UUID registerId;
    private UUID cashierId;
    private UUID managerId;
    private Instant completedAt;

    public static Ticket issue(UUID customerId, TicketType type, String code, LocalDate businessDay) {
        return builder().customerId(customerId).type(type).code(code).businessDay(businessDay)
            .status(TicketStatus.WAITING).build();
    }

    public void assign(CashRegister register, UUID cashier, UUID manager) {
        requireWaiting();
        register.requireAssigned(cashier);
        registerId = register.getId();
        cashierId = cashier;
        managerId = manager;
    }

    public void start(UUID openRegister, UUID cashier) {
        requireWaiting();
        BusinessException.require(isServedAt(openRegister, cashier), QueueError.TICKET_MISMATCH);
        status = TicketStatus.IN_PROGRESS;
    }

    public void complete(TicketType operation, UUID customer, UUID openRegister, UUID cashier, Instant now) {
        boolean matches = status == TicketStatus.IN_PROGRESS && type == operation && customerId.equals(customer)
            && isServedAt(openRegister, cashier);
        BusinessException.require(matches, QueueError.TICKET_MISMATCH);
        status = TicketStatus.COMPLETED;
        completedAt = now;
    }

    public void requireWaiting() {
        BusinessException.require(status == TicketStatus.WAITING, QueueError.TICKET_NOT_WAITING);
    }

    private boolean isServedAt(UUID openRegister, UUID cashier) {
        return Objects.equals(registerId, openRegister) && Objects.equals(cashierId, cashier);
    }
}
