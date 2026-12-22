package com.managementcustomerservice.queue.domain.model;

import com.managementcustomerservice.queue.domain.exception.QueueError;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@Getter
@Builder
public class CashRegister {
    private static final int MAX_CASHIERS = 2;
    private final UUID id;
    private String name;
    private UUID sessionId;
    @Builder.Default
    private List<UUID> cashierIds = List.of();

    public static CashRegister named(String name) {
        return builder().name(name).build();
    }

    public void rename(String newName) {
        name = newName;
    }

    public void assign(UUID cashierId) {
        BusinessException.require(!cashierIds.contains(cashierId), QueueError.CASHIER_ALREADY_ASSIGNED);
        BusinessException.require(cashierIds.size() < MAX_CASHIERS, QueueError.CASH_REGISTER_CAPACITY_EXCEEDED);
        cashierIds = Stream.concat(cashierIds.stream(), Stream.of(cashierId)).toList();
    }

    /**
     * The occupant is the cashier whose live session holds the register, or null when nobody does.
     */
    public void release(UUID cashierId, UUID occupant, UUID servingCashier) {
        requireAssigned(cashierId);
        BusinessException.require(!Objects.equals(occupant, cashierId) && !Objects.equals(servingCashier, cashierId),
            QueueError.CASH_REGISTER_ALREADY_IN_USE);
        cashierIds = cashierIds.stream().filter(assigned -> !assigned.equals(cashierId)).toList();
    }

    public void open(UUID session, UUID cashierId, UUID occupant, UUID servingCashier) {
        requireAssigned(cashierId);
        BusinessException.require(isFreeFor(cashierId, occupant) && isFreeFor(cashierId, servingCashier),
            QueueError.CASH_REGISTER_ALREADY_IN_USE);
        sessionId = session;
    }

    public void close(UUID session, boolean serviceInProgress) {
        BusinessException.require(session.equals(sessionId), QueueError.CASH_REGISTER_NOT_OPEN);
        BusinessException.require(!serviceInProgress, QueueError.SERVICE_IN_PROGRESS);
        sessionId = null;
    }

    public void ensureCanRetire(UUID occupant, boolean hasOpenTickets) {
        BusinessException.require(occupant == null, QueueError.CASH_REGISTER_ALREADY_IN_USE);
        BusinessException.require(!hasOpenTickets, CommonError.OPEN_TICKETS);
    }

    public void vacate() {
        cashierIds = List.of();
        sessionId = null;
    }

    public void requireAssigned(UUID cashierId) {
        BusinessException.require(cashierIds.contains(cashierId), QueueError.CASHIER_NOT_ASSIGNED);
    }

    private static boolean isFreeFor(UUID cashierId, UUID holder) {
        return holder == null || holder.equals(cashierId);
    }
}
