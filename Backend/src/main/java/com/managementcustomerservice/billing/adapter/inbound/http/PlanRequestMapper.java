package com.managementcustomerservice.billing.adapter.inbound.http;

import com.managementcustomerservice.billing.application.PlanDetails;
import contract.model.ServiceInput;
import org.mapstruct.Mapper;

@Mapper
public interface PlanRequestMapper {
    PlanDetails toDetails(ServiceInput input);
}
