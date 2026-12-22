package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.billing.application.port.out.PaymentMethodRepositoryPort;
import com.managementcustomerservice.billing.domain.model.PaymentMethod;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.PaymentMethodEntity;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.mapper.BillingEntityMapper;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.repository.PaymentMethodJpaRepository;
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
class PaymentMethodPersistenceAdapter implements PaymentMethodRepositoryPort {
    private final PaymentMethodJpaRepository repository;
    private final BillingEntityMapper mapper;
    private final Clock clock;

    @Override
    public void requireAvailable(UUID id) {
        repository.findForReference(id).orElseThrow(BusinessException::notFound);
    }

    @Override
    public void lock(UUID id) {
        repository.findForUpdate(id).orElseThrow(BusinessException::notFound);
    }

    @Override
    public UUID save(PaymentMethod method) {
        var entity = method.id() == null ? new PaymentMethodEntity() : repository.getReferenceById(method.id());
        mapper.update(method, entity);
        return repository.saveAndFlush(entity).getId();
    }

    @Override
    public void retire(UUID id) {
        var entity = repository.getReferenceById(id);
        entity.retire(clock.instant());
        repository.saveAndFlush(entity);
    }

    @Override
    public PageResult<PaymentMethod> search(PageQuery query) {
        return Pages.toResult(repository.search(SearchPattern.containing(query.text()), Pages.newestFirst(query)),
            mapper::toDomain);
    }
}
