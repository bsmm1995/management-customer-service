package com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.identity.application.port.out.SessionRepositoryPort;
import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.entity.SessionEntity;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.repository.SessionJpaRepository;
import com.managementcustomerservice.shared.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class SessionPersistenceAdapter implements SessionRepositoryPort {
    private final SessionJpaRepository repository;

    @Override
    public void open(UUID id, long accountId, Instant expiresAt) {
        repository.saveAndFlush(new SessionEntity(id, accountId, expiresAt));
    }

    @Override
    public void close(UUID id) {
        repository.close(id);
    }

    @Override
    public void closeAll(long accountId) {
        repository.closeAll(accountId);
    }

    @Override
    public boolean isActive(UUID id, long accountId, Role role, Instant now) {
        return repository.isActive(id, accountId, role, AccountStatus.ACTIVE, now);
    }

    @Override
    public Optional<Long> findOwner(UUID id, Instant now) {
        return repository.findByIdAndExpiresAtAfter(id, now).map(SessionEntity::getUserId);
    }
}
