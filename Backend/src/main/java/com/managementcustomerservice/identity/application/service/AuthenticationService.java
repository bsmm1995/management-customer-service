package com.managementcustomerservice.identity.application.service;

import com.managementcustomerservice.identity.application.dto.view.IssuedToken;
import com.managementcustomerservice.identity.application.port.in.AuthenticationUseCase;
import com.managementcustomerservice.identity.application.port.out.AccountRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.PasswordHasherPort;
import com.managementcustomerservice.identity.application.port.out.SessionRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.TokenIssuerPort;
import com.managementcustomerservice.identity.domain.exception.IdentityError;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class AuthenticationService implements AuthenticationUseCase {
    private static final Duration SESSION_LIFETIME = Duration.ofMinutes(30);
    private final AccountRepositoryPort accounts;
    private final SessionRepositoryPort sessions;
    private final PasswordHasherPort passwords;
    private final TokenIssuerPort tokens;
    private final CurrentUserPort currentUser;
    private final Clock clock;

    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public IssuedToken login(String username, String password) {
        Instant now = clock.instant();
        var account = accounts.findByUsernameForUpdate(username).filter(found -> found.canSignIn(now));
        boolean valid = passwords.matches(password, account.map(Account::getPasswordHash).orElse(null));
        if (account.isEmpty() || !valid) {
            account.ifPresent(found -> recordFailure(found, now));
            throw new BusinessException(IdentityError.INVALID_CREDENTIALS);
        }
        return openSession(account.get(), now);
    }

    private void recordFailure(Account account, Instant now) {
        account.recordFailedLogin(now);
        accounts.save(account);
    }

    private IssuedToken openSession(Account account, Instant now) {
        account.recordSuccessfulLogin();
        accounts.save(account);
        var session = UUID.randomUUID();
        var expiry = now.plus(SESSION_LIFETIME);
        sessions.open(session, account.getId(), expiry);
        return new IssuedToken(tokens.issue(account.getId(), account.getRole(), session, now, expiry));
    }

    @Override
    @Transactional
    public void logout() {
        sessions.close(currentUser.sessionId());
    }
}
