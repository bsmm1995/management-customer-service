package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.mapper;

import com.managementcustomerservice.billing.application.dto.view.PaymentView;
import com.managementcustomerservice.billing.domain.model.Contract;
import com.managementcustomerservice.billing.domain.model.Money;
import com.managementcustomerservice.billing.domain.model.PaymentMethod;
import com.managementcustomerservice.billing.domain.model.ServicePlan;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.ContractEntity;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.PaymentEntity;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.PaymentMethodEntity;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.ServicePlanEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.math.BigDecimal;

@Mapper
public interface BillingEntityMapper {
    ServicePlan toDomain(ServicePlanEntity entity);

    PaymentMethod toDomain(PaymentMethodEntity entity);

    @Mapping(target = "serviceId", source = "service.id")
    @Mapping(target = "methodId", source = "method.id")
    Contract toDomain(ContractEntity entity);

    @Mapping(target = "contractId", source = "contract.id")
    @Mapping(target = "contractNumber", source = "contract.number")
    @Mapping(target = "paidAt", source = "createdAt")
    PaymentView toView(PaymentEntity entity);

    @Mapping(target = "price", source = "price.amount")
    void update(ServicePlan plan, @MappingTarget ServicePlanEntity entity);

    void update(PaymentMethod method, @MappingTarget PaymentMethodEntity entity);

    @Mapping(target = "service", ignore = true)
    @Mapping(target = "method", ignore = true)
    @Mapping(target = "monthlyPrice", source = "monthlyPrice.amount")
    void update(Contract contract, @MappingTarget ContractEntity entity);

    default Money toMoney(BigDecimal amount) {
        return new Money(amount);
    }
}
