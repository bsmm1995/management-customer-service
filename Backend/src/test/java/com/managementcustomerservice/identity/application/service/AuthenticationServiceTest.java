package com.managementcustomerservice.identity.application.service;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.managementcustomerservice.identity.application.port.out.AccountRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.PasswordHasherPort;
import com.managementcustomerservice.identity.application.port.out.SecretTokenPort;
import com.managementcustomerservice.identity.application.port.out.SessionRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.TokenIssuerPort;
import com.managementcustomerservice.identity.domain.exception.IdentityError;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.identity.domain.model.Session;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {
    private static final UUID ACCOUNT_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2030-01-01T10:00:00Z");
    @Mock
    private AccountRepositoryPort accounts;
    @Mock
    private SessionRepositoryPort sessions;
    @Mock
    private PasswordHasherPort passwords;
    @Mock
    private TokenIssuerPort tokens;
    @Mock
    private SecretTokenPort secrets;
    @Mock
    private CurrentUserPort currentUser;
    private AuthenticationService service;

    @BeforeEach
    void createService() {
        service = new AuthenticationService(accounts, sessions, passwords, tokens, secrets, currentUser, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static Account account(AccountStatus status) {
        return Account.builder().id(ACCOUNT_ID).username("cashier01").passwordHash("hash").role(Role.CASHIER).status(status).build();
    }

    @Test
    void validLoginOpensAThirtyMinuteSession() {
        when(accounts.findByUsernameForUpdate("cashier01")).thenReturn(Optional.of(account(AccountStatus.ACTIVE)));
        when(passwords.matches("secret", "hash")).thenReturn(true);
        when(tokens.issue(eq(ACCOUNT_ID), eq(Role.CASHIER), any(), eq(NOW), eq(NOW.plusSeconds(1800)))).thenReturn("token");
        when(secrets.generate()).thenReturn("restore");
        when(secrets.digest("restore")).thenReturn("digest");
        var opened = service.login("cashier01", "secret");
        assertThat(opened.token().token()).isEqualTo("token");
        assertThat(opened.secret()).isEqualTo("restore");
        assertThat(opened.toString()).doesNotContain("restore", "token");
        var session = ArgumentCaptor.forClass(Session.class);
        verify(sessions).open(session.capture());
        assertThat(session.getValue()).extracting(Session::accountId, Session::secretDigest, Session::expiresAt)
            .containsExactly(ACCOUNT_ID, "digest", NOW.plusSeconds(1800));
    }

    @Test
    void restoringKeepsTheSessionAndItsExpiry() {
        var session = storedSession(NOW.plusSeconds(60));
        when(accounts.findForUpdate(ACCOUNT_ID)).thenReturn(Optional.of(account(AccountStatus.ACTIVE)));
        when(tokens.issue(ACCOUNT_ID, Role.CASHIER, session.id(), NOW, NOW.plusSeconds(60))).thenReturn("token");
        assertThat(service.restore("restore").token()).isEqualTo("token");
        verify(sessions, never()).open(any());
    }

    @Test
    void expiredAndUnknownSessionsAreNotRestored() {
        storedSession(NOW);
        when(secrets.digest("unknown")).thenReturn("other");
        when(sessions.findBySecretDigest("other")).thenReturn(Optional.empty());
        assertRejected(CommonError.UNAUTHORIZED, () -> service.restore("restore"));
        assertRejected(CommonError.UNAUTHORIZED, () -> service.restore("unknown"));
        verifyNoInteractions(accounts, tokens);
    }

    @Test
    void blockedAccountsDoNotRestoreTheirSession() {
        storedSession(NOW.plusSeconds(60));
        when(accounts.findForUpdate(ACCOUNT_ID)).thenReturn(Optional.of(account(AccountStatus.BLOCKED)));
        assertRejected(CommonError.UNAUTHORIZED, () -> service.restore("restore"));
        verifyNoInteractions(tokens);
    }

    private Session storedSession(Instant expiresAt) {
        var session = new Session(UUID.randomUUID(), ACCOUNT_ID, "digest", expiresAt);
        when(secrets.digest("restore")).thenReturn("digest");
        when(sessions.findBySecretDigest("digest")).thenReturn(Optional.of(session));
        return session;
    }

    @Test
    void wrongPasswordIsRecorded() {
        var account = account(AccountStatus.ACTIVE);
        when(accounts.findByUsernameForUpdate("cashier01")).thenReturn(Optional.of(account));
        assertRejected(IdentityError.INVALID_CREDENTIALS, () -> service.login("cashier01", "wrong"));
        assertThat(account.getAttempts().failures()).isOne();
        verify(accounts).save(account);
        verifyNoInteractions(sessions, tokens);
    }

    @Test
    void unknownAndUnavailableAccountsCostTheSameHash() {
        when(accounts.findByUsernameForUpdate("unknown01")).thenReturn(Optional.empty());
        when(accounts.findByUsernameForUpdate("cashier01")).thenReturn(Optional.of(account(AccountStatus.BLOCKED)));
        assertRejected(IdentityError.INVALID_CREDENTIALS, () -> service.login("unknown01", "secret"));
        assertRejected(IdentityError.INVALID_CREDENTIALS, () -> service.login("cashier01", "secret"));
        verify(passwords, times(2)).matches("secret", null);
        verify(accounts, never()).save(any());
    }

    @Test
    void logoutClosesOnlyTheCurrentSession() {
        var session = UUID.randomUUID();
        when(currentUser.sessionId()).thenReturn(session);
        service.logout();
        verify(sessions).close(session);
    }
}
