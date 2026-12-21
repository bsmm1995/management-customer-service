package com.managementcustomerservice.identity.application.service;

import com.managementcustomerservice.identity.application.port.in.StaffDirectoryUseCase;
import com.managementcustomerservice.identity.application.port.out.AccountRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.SessionRepositoryPort;
import com.managementcustomerservice.identity.domain.exception.IdentityError;
import com.managementcustomerservice.shared.domain.exception.BusinessException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class StaffDirectoryService implements StaffDirectoryUseCase {
    private final AccountRepositoryPort accounts;
    private final SessionRepositoryPort sessions;
    private final Clock clock;

    @Override
    public void requireActiveCashier(long id) {
        var account = accounts.findForUpdate(id).orElseThrow(BusinessException::notFound);
        BusinessException.require(account.canServeRegisters(), IdentityError.CASHIER_UNAVAILABLE);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> findSessionOwner(UUID sessionId) {
        return sessions.findOwner(sessionId, clock.instant());
    }
}
