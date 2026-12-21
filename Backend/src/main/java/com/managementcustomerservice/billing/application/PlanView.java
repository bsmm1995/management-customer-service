package com.managementcustomerservice.billing.application;

import java.math.BigDecimal;

public record PlanView(Long id, String name, String description, String equipment, long speedMbps, BigDecimal price) {
}
