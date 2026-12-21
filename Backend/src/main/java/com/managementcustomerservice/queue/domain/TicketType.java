package com.managementcustomerservice.queue.domain;

import com.managementcustomerservice.shared.domain.Problem;

public enum TicketType {
    SUBSCRIPTION("CS"), PAYMENT("PS"), CHANGE_PLAN("CP"), CHANGE_METHOD("CM"), CANCELLATION("CA");

    private final String prefix;

    TicketType(String prefix) {
        this.prefix = prefix;
    }

    public String prefix(boolean hasContract) {
        Problem.require(this == SUBSCRIPTION || hasContract, QueueError.CONTRACT_REQUIRED);
        return prefix;
    }
}
