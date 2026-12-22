package com.managementcustomerservice.identity.application.port.out;

import com.managementcustomerservice.identity.domain.model.PasswordReset;

import java.util.Optional;

public interface PasswordResetRepositoryPort {
    Optional<PasswordReset> findByAccount(long accountId);

    Optional<PasswordReset> findByDigest(String digest);

    /**
     * Replaces any earlier request of the account.
     */
    void save(PasswordReset reset);

    void deleteByAccount(long accountId);
}
