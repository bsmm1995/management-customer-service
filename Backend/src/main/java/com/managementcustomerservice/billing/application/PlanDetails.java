package com.managementcustomerservice.billing.application;

import java.math.BigDecimal;

public record PlanDetails(String name, String description, String equipment, long speedMbps, BigDecimal price) {
}
