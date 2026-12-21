package com.managementcustomerservice.billing.domain;

public enum ContractStatus {
    ACTIVE, RENEWED, REPLACED, CANCELLED;

    public boolean isCurrent() {
        return this == ACTIVE || this == RENEWED;
    }
}
