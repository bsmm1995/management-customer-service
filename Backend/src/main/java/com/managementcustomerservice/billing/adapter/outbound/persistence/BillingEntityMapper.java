package com.managementcustomerservice.billing.adapter.outbound.persistence;

import com.managementcustomerservice.billing.application.ContractView;
import com.managementcustomerservice.billing.application.MethodView;
import com.managementcustomerservice.billing.application.PaymentView;
import com.managementcustomerservice.billing.application.PlanDetails;
import com.managementcustomerservice.billing.application.PlanView;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper
interface BillingEntityMapper {
    PlanView toView(ServiceEntity service);

    MethodView toView(MethodEntity method);

    @Mapping(target = "serviceId", source = "service.id")
    @Mapping(target = "serviceName", source = "service.name")
    @Mapping(target = "methodId", source = "method.id")
    @Mapping(target = "methodName", source = "method.name")
    ContractView toView(ContractEntity contract);

    @Mapping(target = "contractId", source = "contract.id")
    @Mapping(target = "paidAt", source = "createdAt")
    PaymentView toView(PaymentEntity payment);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    void apply(PlanDetails details, @MappingTarget ServiceEntity service);
}
