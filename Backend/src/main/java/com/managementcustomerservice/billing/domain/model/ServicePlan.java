package com.managementcustomerservice.billing.domain.model;

import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;

import java.util.UUID;

public record ServicePlan(UUID id, String name, String description, String equipment, long speedMbps, Money price) {
    public ServicePlan {
        BusinessException.require(speedMbps > 0, CommonError.VALIDATION_FAILED);
    }
}
