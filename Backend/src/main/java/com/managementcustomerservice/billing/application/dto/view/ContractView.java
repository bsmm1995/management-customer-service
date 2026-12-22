package com.managementcustomerservice.billing.application.dto.view;

import com.managementcustomerservice.billing.domain.model.ContractStatus;

import java.time.LocalDate;

public record ContractView(long id, long customerId, String customerName, long serviceId, String serviceName,
                           long methodId, String methodName, LocalDate startDate, LocalDate endDate,
                           ContractStatus status) {
}
