package com.managementcustomerservice.queue.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TicketType {
    SUBSCRIPTION("CS"), PAYMENT("PS"), CHANGE_PLAN("CP"), CHANGE_METHOD("CM"), CANCELLATION("CA");

    private final String prefix;

    public boolean requiresContract() {
        return this != SUBSCRIPTION;
    }
}
