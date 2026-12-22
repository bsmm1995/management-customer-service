package com.managementcustomerservice.customer.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.customer.application.dto.view.CustomerView;
import com.managementcustomerservice.customer.application.port.out.CustomerRepositoryPort;
import com.managementcustomerservice.customer.domain.model.Customer;
import com.managementcustomerservice.customer.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import com.managementcustomerservice.customer.infrastructure.adapter.out.persistence.mapper.CustomerEntityMapper;
import com.managementcustomerservice.customer.infrastructure.adapter.out.persistence.repository.CustomerJpaRepository;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query.Pages;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query.SearchPattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Clock;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class CustomerPersistenceAdapter implements CustomerRepositoryPort {
    private final CustomerJpaRepository repository;
    private final CustomerEntityMapper mapper;
    private final Clock clock;

    @Override
    public Optional<Customer> findForUpdate(UUID id) {
        return repository.findForUpdate(id).map(mapper::toDomain);
    }

    @Override
    public Optional<UUID> findIdByAccount(UUID accountId) {
        return repository.findByUserIdAndDeletedAtIsNull(accountId).map(CustomerEntity::getId);
    }

    @Override
    public UUID save(Customer customer) {
        var entity = customer.getId() == null ? new CustomerEntity() : repository.getReferenceById(customer.getId());
        mapper.update(customer, entity);
        return repository.saveAndFlush(entity).getId();
    }

    @Override
    public void retire(UUID id) {
        var entity = repository.getReferenceById(id);
        entity.retire(clock.instant());
        repository.saveAndFlush(entity);
    }

    @Override
    public PageResult<CustomerView> search(PageQuery query) {
        return Pages.toResult(repository.search(SearchPattern.containing(query.text()), Pages.newestFirst(query)),
            mapper::toView);
    }

    @Override
    public Optional<CustomerView> findByIdentification(String identification) {
        return repository.findByIdentificationAndDeletedAtIsNull(identification).map(mapper::toView);
    }
}
