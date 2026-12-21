package com.managementcustomerservice.billing.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentView(Long id, Long contractId, BigDecimal amount, Instant paidAt) {
}
