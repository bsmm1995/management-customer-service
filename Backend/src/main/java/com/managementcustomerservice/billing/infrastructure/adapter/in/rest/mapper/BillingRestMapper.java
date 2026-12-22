package com.managementcustomerservice.billing.infrastructure.adapter.in.rest.mapper;

import com.managementcustomerservice.billing.application.dto.command.ServicePlanCommand;
import com.managementcustomerservice.billing.application.dto.view.ContractView;
import com.managementcustomerservice.billing.application.dto.view.PaymentView;
import com.managementcustomerservice.billing.domain.model.ContractTerms;
import com.managementcustomerservice.billing.domain.model.PaymentMethod;
import com.managementcustomerservice.billing.domain.model.ServicePlan;
import com.managementcustomerservice.generated.model.ContractDto;
import com.managementcustomerservice.generated.model.CreateContractRequestDto;
import com.managementcustomerservice.generated.model.PaymentDto;
import com.managementcustomerservice.generated.model.PaymentMethodDto;
import com.managementcustomerservice.generated.model.ServicePlanDto;
import com.managementcustomerservice.generated.model.ServicePlanRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
public interface BillingRestMapper {
    ServicePlanCommand toCommand(ServicePlanRequestDto request);

    ContractTerms toTerms(CreateContractRequestDto request);

    List<ContractDto> toContractDtos(List<ContractView> contracts);

    List<PaymentDto> toPaymentDtos(List<PaymentView> payments);

    List<ServicePlanDto> toPlanDtos(List<ServicePlan> plans);

    @Mapping(target = "price", source = "price.amount")
    ServicePlanDto toDto(ServicePlan plan);

    List<PaymentMethodDto> toMethodDtos(List<PaymentMethod> methods);
}
