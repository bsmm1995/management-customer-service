package com.managementcustomerservice.identity.application.service;

import com.managementcustomerservice.identity.application.port.in.PasswordRecoveryUseCase;
import com.managementcustomerservice.identity.application.port.out.AccountRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.PasswordHasherPort;
import com.managementcustomerservice.identity.application.port.out.PasswordResetNotifierPort;
import com.managementcustomerservice.identity.application.port.out.PasswordResetRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.ResetTokenPort;
import com.managementcustomerservice.identity.application.port.out.SessionRepositoryPort;
import com.managementcustomerservice.identity.domain.exception.IdentityError;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.identity.domain.model.PasswordReset;
import com.managementcustomerservice.shared.domain.exception.BusinessException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@Transactional
@RequiredArgsConstructor
class PasswordRecoveryService implements PasswordRecoveryUseCase {
    private final AccountRepositoryPort accounts;
    private final PasswordResetRepositoryPort resets;
    private final SessionRepositoryPort sessions;
    private final ResetTokenPort tokens;
    private final PasswordHasherPort passwords;
    private final PasswordResetNotifierPort notifier;
    private final Clock clock;

    @Override
    public void requestReset(String email) {
        Instant now = clock.instant();
        accounts.findByEmailForUpdate(email).filter(Account::isActive)
            .filter(account -> resets.findByAccount(account.getId()).filter(last -> last.blocksNewRequest(now)).isEmpty())
            .ifPresent(account -> sendLink(account, now));
    }

    private void sendLink(Account account, Instant now) {
        String token = tokens.generate();
        resets.save(PasswordReset.issue(tokens.digest(token), account.getId(), now));
        notifier.sendResetLink(account.getEmail(), token);
    }

    @Override
    public void reset(String token, String newPassword) {
        var account = resets.findByDigest(tokens.digest(token)).filter(reset -> reset.isValid(clock.instant()))
            .flatMap(reset -> accounts.findForUpdate(reset.accountId())).filter(Account::isActive)
            .orElseThrow(() -> new BusinessException(IdentityError.INVALID_RESET_TOKEN));
        account.changePassword(passwords.hash(newPassword));
        accounts.save(account);
        resets.deleteByAccount(account.getId());
        sessions.closeAll(account.getId());
    }
}
