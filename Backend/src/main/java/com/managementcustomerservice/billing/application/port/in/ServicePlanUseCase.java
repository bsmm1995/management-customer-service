package com.managementcustomerservice.billing.application.port.in;

import com.managementcustomerservice.billing.application.dto.command.ServicePlanCommand;
import com.managementcustomerservice.billing.domain.model.ServicePlan;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.UUID;

public interface ServicePlanUseCase {
    UUID create(ServicePlanCommand command);

    void update(UUID id, ServicePlanCommand command);

    void retire(UUID id);

    PageResult<ServicePlan> list(PageQuery query);
}
