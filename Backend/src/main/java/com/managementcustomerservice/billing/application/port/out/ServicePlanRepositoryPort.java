package com.managementcustomerservice.billing.application.port.out;

import com.managementcustomerservice.billing.domain.model.ServicePlan;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.UUID;

public interface ServicePlanRepositoryPort {
    /**
     * Keeps the plan from being retired while a contract starts to reference it.
     */
    ServicePlan requireAvailable(UUID id);

    void lock(UUID id);

    UUID save(ServicePlan plan);

    void retire(UUID id);

    PageResult<ServicePlan> search(PageQuery query);
}
