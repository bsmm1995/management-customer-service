package com.managementcustomerservice.billing.application.dto.view;

import com.managementcustomerservice.billing.domain.model.ContractStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContractView(UUID id, long number, UUID customerId, String customerName, UUID serviceId, String serviceName,
                           BigDecimal monthlyPrice,
                           UUID methodId, String methodName, LocalDate startDate, LocalDate endDate,
                           ContractStatus status) {
}
