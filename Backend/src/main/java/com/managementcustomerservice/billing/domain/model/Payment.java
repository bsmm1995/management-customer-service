package com.managementcustomerservice.billing.domain.model;

public record Payment(long contractId, long ticketId, Money amount) {
}
