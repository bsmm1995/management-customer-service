package com.managementcustomerservice.billing.domain.model;

import java.util.UUID;

public record Payment(UUID contractId, UUID ticketId, Money amount) {
}
