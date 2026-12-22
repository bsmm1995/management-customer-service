package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.billing.application.dto.view.PaymentView;
import com.managementcustomerservice.billing.application.port.out.PaymentRepositoryPort;
import com.managementcustomerservice.billing.domain.model.Payment;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.PaymentEntity;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.mapper.BillingEntityMapper;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.repository.ContractJpaRepository;
import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.repository.PaymentJpaRepository;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Clock;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class PaymentPersistenceAdapter implements PaymentRepositoryPort {
    private final PaymentJpaRepository repository;
    private final ContractJpaRepository contracts;
    private final BillingEntityMapper mapper;
    private final Clock clock;

    @Override
    public UUID save(Payment payment) {
        var entity = new PaymentEntity();
        entity.setContract(contracts.getReferenceById(payment.contractId()));
        entity.setTicketId(payment.ticketId());
        entity.setAmount(payment.amount().amount());
        return repository.saveAndFlush(entity).getId();
    }

    @Override
    public void retire(UUID id) {
        var entity = repository.findForUpdate(id).orElseThrow(BusinessException::notFound);
        entity.retire(clock.instant());
        repository.saveAndFlush(entity);
    }

    @Override
    public PageResult<PaymentView> search(PageQuery query) {
        var page = Pages.newestFirst(query);
        var payments = query.text().isEmpty() ? repository.findByDeletedAtIsNull(page)
            : repository.findByContractNumberAndDeletedAtIsNull(RecordNumber.parse(query.text()), page);
        return Pages.toResult(payments, mapper::toView);
    }
}
