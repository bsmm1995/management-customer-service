package com.managementcustomerservice.billing.application.port.out;

import com.managementcustomerservice.billing.domain.model.ServicePlan;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

public interface ServicePlanRepositoryPort {
    /**
     * Keeps the plan from being retired while a contract starts to reference it.
     */
    void requireAvailable(long id);

    void lock(long id);

    long save(ServicePlan plan);

    void retire(long id);

    PageResult<ServicePlan> search(PageQuery query);
}
