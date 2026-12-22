package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.billing.application.dto.view.ContractView;
import com.managementcustomerservice.billing.application.port.out.ContractRepositoryPort;
import com.managementcustomerservice.billing.domain.model.Contract;
import com.managementcustomerservice.billing.domain.model.ContractStatus;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.ContractEntity;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.mapper.BillingEntityMapper;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.repository.ContractJpaRepository;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.repository.PaymentMethodJpaRepository;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.repository.ServicePlanJpaRepository;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query.SqlPageReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
class ContractPersistenceAdapter implements ContractRepositoryPort {
    private static final Set<ContractStatus> CURRENT = Arrays.stream(ContractStatus.values())
        .filter(ContractStatus::isCurrent).collect(Collectors.toUnmodifiableSet());
    private static final String SEARCH = """
        select k.id, k.number, k.monthly_price, k.start_date, k.end_date, k.status,
            k.customer_id, c.first_name || ' ' || c.last_name as customer_name,
            k.service_id, p.name as service_name,
            k.method_id, m.name as method_name
        from contracts k
        join customers c on c.id = k.customer_id
        join services p on p.id = k.service_id
        join methods m on m.id = k.method_id
        where k.deleted_at is null
            and k.number = coalesce(cast(:number as bigint), k.number)
            and k.customer_id = coalesce(cast(:customer as uuid), k.customer_id)
        """;
    private final ContractJpaRepository repository;
    private final ServicePlanJpaRepository plans;
    private final PaymentMethodJpaRepository methods;
    private final BillingEntityMapper mapper;
    private final SqlPageReader pages;
    private final Clock clock;

    @Override
    public Optional<Contract> findForUpdate(UUID id) {
        return repository.findForUpdate(id).map(mapper::toDomain);
    }

    @Override
    public UUID save(Contract contract) {
        var entity = contract.getId() == null ? new ContractEntity() : repository.getReferenceById(contract.getId());
        mapper.update(contract, entity);
        entity.setService(plans.getReferenceById(contract.getServiceId()));
        entity.setMethod(methods.getReferenceById(contract.getMethodId()));
        return repository.saveAndFlush(entity).getId();
    }

    @Override
    public void retire(UUID id) {
        var entity = repository.getReferenceById(id);
        entity.retire(clock.instant());
        repository.saveAndFlush(entity);
    }

    @Override
    public boolean existsCurrentForCustomer(UUID customerId, LocalDate today) {
        return repository.existsByCustomerIdAndStatusInAndEndDateGreaterThanEqualAndDeletedAtIsNull(customerId, CURRENT, today);
    }

    @Override
    public boolean existsCurrentForService(UUID serviceId, LocalDate today) {
        return repository.existsByServiceIdAndStatusInAndEndDateGreaterThanEqualAndDeletedAtIsNull(serviceId, CURRENT, today);
    }

    @Override
    public boolean existsCurrentForMethod(UUID methodId, LocalDate today) {
        return repository.existsByMethodIdAndStatusInAndEndDateGreaterThanEqualAndDeletedAtIsNull(methodId, CURRENT, today);
    }

    @Override
    public PageResult<ContractView> search(PageQuery query, UUID customerId) {
        var values = new HashMap<String, Object>();
        values.put("number", query.text().isEmpty() ? null : RecordNumber.parse(query.text()));
        values.put("customer", customerId);
        return pages.read(ContractView.class, query, SEARCH, "id desc", values);
    }
}
