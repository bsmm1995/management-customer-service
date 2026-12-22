package com.managementcustomerservice.customer.domain.model;

import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class Customer {
    private final UUID id;
    private final UUID accountId;
    private CustomerDetails details;
    private CustomerStatus status;

    /**
     * The account is null for customers created at the counter.
     */
    public static Customer register(CustomerDetails details, UUID accountId) {
        return builder().accountId(accountId).details(details).status(CustomerStatus.ACTIVE).build();
    }

    public void update(CustomerDetails newDetails) {
        details = newDetails;
    }

    public void changeStatus(CustomerStatus newStatus, boolean hasOpenTickets) {
        BusinessException.require(newStatus == CustomerStatus.ACTIVE || !hasOpenTickets, CommonError.OPEN_TICKETS);
        status = newStatus;
    }

    public void ensureCanRetire(boolean hasCurrentContract, boolean hasOpenTickets) {
        BusinessException.require(!hasCurrentContract, CommonError.ACTIVE_CONTRACT);
        BusinessException.require(!hasOpenTickets, CommonError.OPEN_TICKETS);
    }

    public boolean isActive() {
        return status == CustomerStatus.ACTIVE;
    }

    public boolean hasAccount() {
        return accountId != null;
    }
}
