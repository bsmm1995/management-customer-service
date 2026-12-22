package com.managementcustomerservice.billing.application.dto.command;

import com.managementcustomerservice.billing.domain.model.Money;
import com.managementcustomerservice.billing.domain.model.ServicePlan;

import java.math.BigDecimal;
import java.util.UUID;

public record ServicePlanCommand(String name, String description, String equipment, long speedMbps, BigDecimal price) {
    public ServicePlan toPlan(UUID id) {
        return new ServicePlan(id, name, description, equipment, speedMbps, new Money(price));
    }
}
