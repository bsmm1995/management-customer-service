package com.managementcustomerservice.identity.application.service;

import com.managementcustomerservice.identity.application.dto.view.IssuedToken;
import com.managementcustomerservice.identity.application.dto.view.OpenedSession;
import com.managementcustomerservice.identity.application.port.in.AuthenticationUseCase;
import com.managementcustomerservice.identity.application.port.out.AccountRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.PasswordHasherPort;
import com.managementcustomerservice.identity.application.port.out.SecretTokenPort;
import com.managementcustomerservice.identity.application.port.out.SessionRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.TokenIssuerPort;
import com.managementcustomerservice.identity.domain.exception.IdentityError;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.identity.domain.model.Session;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
class AuthenticationService implements AuthenticationUseCase {
    private final AccountRepositoryPort accounts;
    private final SessionRepositoryPort sessions;
    private final PasswordHasherPort passwords;
    private final TokenIssuerPort tokens;
    private final SecretTokenPort secrets;
    private final CurrentUserPort currentUser;
    private final Clock clock;

    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public OpenedSession login(String username, String password) {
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

    private OpenedSession openSession(Account account, Instant now) {
        account.recordSuccessfulLogin();
        accounts.save(account);
        String secret = secrets.generate();
        var session = Session.open(account.getId(), secrets.digest(secret), now);
        sessions.open(session);
        return new OpenedSession(issueToken(account, session, now), secret, Session.LIFETIME);
    }

    @Override
    @Transactional
    public IssuedToken restore(String secret) {
        Instant now = clock.instant();
        var session = sessions.findBySecretDigest(secrets.digest(secret)).filter(found -> found.isValid(now))
            .orElseThrow(() -> new BusinessException(CommonError.UNAUTHORIZED));
        var account = accounts.findForUpdate(session.accountId()).filter(Account::isActive)
            .orElseThrow(() -> new BusinessException(CommonError.UNAUTHORIZED));
        return issueToken(account, session, now);
    }

    private IssuedToken issueToken(Account account, Session session, Instant now) {
        return new IssuedToken(tokens.issue(account.getId(), account.getRole(), session.id(), now, session.expiresAt()));
    }

    @Override
    @Transactional
    public void logout() {
        sessions.close(currentUser.sessionId());
    }
}
