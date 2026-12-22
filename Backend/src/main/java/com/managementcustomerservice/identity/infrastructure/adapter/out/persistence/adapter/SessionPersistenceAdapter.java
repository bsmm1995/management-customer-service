package com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.identity.application.port.out.SessionRepositoryPort;
import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.identity.domain.model.Session;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.entity.SessionEntity;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.mapper.IdentityEntityMapper;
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
    private final IdentityEntityMapper mapper;

    @Override
    public void open(Session session) {
        repository.saveAndFlush(mapper.toEntity(session));
    }

    @Override
    public void close(UUID id) {
        repository.close(id);
    }

    @Override
    public void closeAll(UUID accountId) {
        repository.closeAll(accountId);
    }

    @Override
    public boolean isActive(UUID id, UUID accountId, Role role, Instant now) {
        return repository.isActive(id, accountId, role, AccountStatus.ACTIVE, now);
    }

    @Override
    public Optional<Session> findBySecretDigest(String digest) {
        return repository.findBySecretDigest(digest).map(mapper::toDomain);
    }

    @Override
    public Optional<UUID> findOwner(UUID id, Instant now) {
        return repository.findByIdAndExpiresAtAfter(id, now).map(SessionEntity::getUserId);
    }
}
