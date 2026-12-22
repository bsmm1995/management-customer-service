package com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.identity.application.port.out.PasswordResetRepositoryPort;
import com.managementcustomerservice.identity.domain.model.PasswordReset;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.mapper.IdentityEntityMapper;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.repository.PasswordResetJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
class PasswordResetPersistenceAdapter implements PasswordResetRepositoryPort {
    private final PasswordResetJpaRepository repository;
    private final IdentityEntityMapper mapper;

    @Override
    public Optional<PasswordReset> findByAccount(long accountId) {
        return repository.findByUserId(accountId).map(mapper::toDomain);
    }

    @Override
    public Optional<PasswordReset> findByDigest(String digest) {
        return repository.findById(digest).map(mapper::toDomain);
    }

    @Override
    public void save(PasswordReset reset) {
        repository.deleteByAccount(reset.accountId());
        repository.saveAndFlush(mapper.toEntity(reset));
    }

    @Override
    public void deleteByAccount(long accountId) {
        repository.deleteByAccount(accountId);
    }
}
