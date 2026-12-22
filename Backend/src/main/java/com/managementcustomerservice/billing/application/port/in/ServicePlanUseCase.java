package com.managementcustomerservice.billing.application.port.in;

import com.managementcustomerservice.billing.application.dto.command.ServicePlanCommand;
import com.managementcustomerservice.billing.domain.model.ServicePlan;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

public interface ServicePlanUseCase {
    long create(ServicePlanCommand command);

    void update(long id, ServicePlanCommand command);

    void retire(long id);

    PageResult<ServicePlan> list(PageQuery query);
}
