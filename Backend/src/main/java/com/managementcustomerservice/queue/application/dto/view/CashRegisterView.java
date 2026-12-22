package com.managementcustomerservice.queue.application.dto.view;

import com.managementcustomerservice.queue.domain.model.RegisterOccupancy;

import java.util.List;
import java.util.UUID;

public record CashRegisterView(UUID id, String name, RegisterOccupancy session, List<AssignedCashierView> cashiers) {
}
