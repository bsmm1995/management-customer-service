package com.managementcustomerservice.queue.application;

import com.managementcustomerservice.queue.domain.RegisterSession;

import java.util.List;

public record RegisterView(long id, String name, RegisterSession session, List<AssignedCashier> cashiers) {
    public record AssignedCashier(long id, String username) {
    }
}
