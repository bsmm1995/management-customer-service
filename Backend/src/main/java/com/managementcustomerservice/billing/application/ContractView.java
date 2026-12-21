package com.managementcustomerservice.billing.application;

import com.managementcustomerservice.billing.domain.ContractStatus;

import java.time.LocalDate;

public record ContractView(Long id, Long customerId, String customerName, Long serviceId, String serviceName,
                           Long methodId, String methodName, LocalDate startDate, LocalDate endDate,
                           ContractStatus status) {
}
