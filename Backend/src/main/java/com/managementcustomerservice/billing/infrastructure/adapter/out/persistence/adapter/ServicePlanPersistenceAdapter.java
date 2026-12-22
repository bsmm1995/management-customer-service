package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.billing.application.port.out.ServicePlanRepositoryPort;
import com.managementcustomerservice.billing.domain.model.ServicePlan;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.ServicePlanEntity;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.mapper.BillingEntityMapper;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.repository.ServicePlanJpaRepository;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query.Pages;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query.SearchPattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Clock;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class ServicePlanPersistenceAdapter implements ServicePlanRepositoryPort {
    private final ServicePlanJpaRepository repository;
    private final BillingEntityMapper mapper;
    private final Clock clock;

    @Override
    public ServicePlan requireAvailable(UUID id) {
        return repository.findForReference(id).map(mapper::toDomain).orElseThrow(BusinessException::notFound);
    }

    @Override
    public void lock(UUID id) {
        repository.findForUpdate(id).orElseThrow(BusinessException::notFound);
    }

    @Override
    public UUID save(ServicePlan plan) {
        var entity = plan.id() == null ? new ServicePlanEntity() : repository.getReferenceById(plan.id());
        mapper.update(plan, entity);
        return repository.saveAndFlush(entity).getId();
    }

    @Override
    public void retire(UUID id) {
        var entity = repository.getReferenceById(id);
        entity.retire(clock.instant());
        repository.saveAndFlush(entity);
    }

    @Override
    public PageResult<ServicePlan> search(PageQuery query) {
        return Pages.toResult(repository.search(SearchPattern.containing(query.text()), Pages.newestFirst(query)),
            mapper::toDomain);
    }
}
