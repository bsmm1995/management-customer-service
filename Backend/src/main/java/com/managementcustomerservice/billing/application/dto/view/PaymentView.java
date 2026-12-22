package com.managementcustomerservice.billing.application.dto.view;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentView(UUID id, Long number, UUID contractId, Long contractNumber, BigDecimal amount, Instant paidAt) {
}
