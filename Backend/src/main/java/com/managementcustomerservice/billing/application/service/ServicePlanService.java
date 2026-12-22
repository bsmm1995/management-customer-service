package com.managementcustomerservice.billing.application.service;

import com.managementcustomerservice.billing.application.dto.command.ServicePlanCommand;
import com.managementcustomerservice.billing.application.port.in.ServicePlanUseCase;
import com.managementcustomerservice.billing.application.port.out.ContractRepositoryPort;
import com.managementcustomerservice.billing.application.port.out.ServicePlanRepositoryPort;
import com.managementcustomerservice.billing.domain.exception.BillingError;
import com.managementcustomerservice.billing.domain.model.ServicePlan;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class ServicePlanService implements ServicePlanUseCase {
    private final ServicePlanRepositoryPort plans;
    private final ContractRepositoryPort contracts;
    private final CurrentUserPort currentUser;
    private final Clock clock;

    @Override
    public UUID create(ServicePlanCommand command) {
        currentUser.requireAnyRole(Role.ADMIN);
        return plans.save(command.toPlan(null));
    }

    @Override
    public void update(UUID id, ServicePlanCommand command) {
        currentUser.requireAnyRole(Role.ADMIN);
        plans.lock(id);
        plans.save(command.toPlan(id));
    }

    @Override
    public void retire(UUID id) {
        currentUser.requireAnyRole(Role.ADMIN);
        plans.lock(id);
        BusinessException.require(!contracts.existsCurrentForService(id, LocalDate.now(clock)), BillingError.CATALOG_IN_USE);
        plans.retire(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<ServicePlan> list(PageQuery query) {
        return plans.search(query);
    }
}
