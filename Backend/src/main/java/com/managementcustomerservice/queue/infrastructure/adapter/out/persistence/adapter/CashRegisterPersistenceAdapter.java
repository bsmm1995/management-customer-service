package com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.queue.application.port.out.CashRegisterRepositoryPort;
import com.managementcustomerservice.queue.domain.model.CashRegister;
import com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.entity.CashRegisterEntity;
import com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.mapper.QueueEntityMapper;
import com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.repository.CashRegisterJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Clock;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class CashRegisterPersistenceAdapter implements CashRegisterRepositoryPort {
    private final CashRegisterJpaRepository repository;
    private final QueueEntityMapper mapper;
    private final Clock clock;

    @Override
    public Optional<CashRegister> findForUpdate(UUID id) {
        return repository.findForUpdate(id).map(mapper::toDomain);
    }

    @Override
    public Optional<CashRegister> findBySessionForUpdate(UUID sessionId) {
        return repository.findBySessionForUpdate(sessionId).map(mapper::toDomain);
    }

    @Override
    public UUID save(CashRegister register) {
        var entity = register.getId() == null ? new CashRegisterEntity() : repository.getReferenceById(register.getId());
        entity.setName(register.getName());
        entity.setSessionId(register.getSessionId());
        entity.assignCashiers(register.getCashierIds());
        return repository.saveAndFlush(entity).getId();
    }

    @Override
    public void retire(UUID id) {
        var entity = repository.getReferenceById(id);
        entity.retire(clock.instant());
        repository.saveAndFlush(entity);
    }

    @Override
    public void releaseCashier(UUID cashierId) {
        repository.releaseCashier(cashierId);
    }
}
