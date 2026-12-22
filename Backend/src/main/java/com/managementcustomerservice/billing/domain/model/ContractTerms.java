package com.managementcustomerservice.billing.domain.model;

import java.time.LocalDate;
import java.util.UUID;

public record ContractTerms(UUID customerId, UUID serviceId, UUID methodId, LocalDate endDate) {
}
