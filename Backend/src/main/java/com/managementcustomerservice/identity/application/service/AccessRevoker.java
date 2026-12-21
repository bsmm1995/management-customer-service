package com.managementcustomerservice.identity.application.service;

import com.managementcustomerservice.identity.application.port.out.PasswordResetRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.SessionRepositoryPort;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Ends every session and pending password reset of an account.
 */
@Component
@RequiredArgsConstructor
class AccessRevoker {
    private final SessionRepositoryPort sessions;
    private final PasswordResetRepositoryPort resets;

    void revoke(long accountId) {
        sessions.closeAll(accountId);
        resets.deleteByAccount(accountId);
    }
}
