package com.managementcustomerservice.queue.application.dto.view;

import com.managementcustomerservice.queue.domain.model.RegisterOccupancy;

import java.util.List;

public record CashRegisterView(long id, String name, RegisterOccupancy session, List<AssignedCashierView> cashiers) {
}
