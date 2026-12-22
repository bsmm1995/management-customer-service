package com.managementcustomerservice.identity.application.port.out;

import com.managementcustomerservice.identity.domain.model.PasswordReset;

import java.util.Optional;
import java.util.UUID;

public interface PasswordResetRepositoryPort {
    Optional<PasswordReset> findByAccount(UUID accountId);

    Optional<PasswordReset> findByDigest(String digest);

    /**
     * Replaces any earlier request of the account.
     */
    void save(PasswordReset reset);

    void deleteByAccount(UUID accountId);
}
