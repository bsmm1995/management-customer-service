package com.managementcustomerservice.billing.domain.model;

import java.time.LocalDate;

public record ContractTerms(long customerId, long serviceId, long methodId, LocalDate endDate) {
}
