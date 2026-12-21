package com.managementcustomerservice.shared.domain.model;

public enum Role {
    ADMIN, MANAGER, CASHIER, CUSTOMER;

    public boolean isStaff() {
        return this == MANAGER || this == CASHIER;
    }
}
