package com.managementcustomerservice.identity.application.service;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.managementcustomerservice.identity.application.port.out.AccountRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.PasswordHasherPort;
import com.managementcustomerservice.identity.application.port.out.PasswordResetNotifierPort;
import com.managementcustomerservice.identity.application.port.out.PasswordResetRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.SecretTokenPort;
import com.managementcustomerservice.identity.application.port.out.SessionRepositoryPort;
import com.managementcustomerservice.identity.domain.exception.IdentityError;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.identity.domain.model.PasswordReset;
import com.managementcustomerservice.shared.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class PasswordRecoveryServiceTest {
    private static final UUID ACCOUNT_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2030-01-01T10:00:00Z");
    private static final String EMAIL = "cashier@example.org";
    @Mock
    private AccountRepositoryPort accounts;
    @Mock
    private PasswordResetRepositoryPort resets;
    @Mock
    private SessionRepositoryPort sessions;
    @Mock
    private SecretTokenPort tokens;
    @Mock
    private PasswordHasherPort passwords;
    @Mock
    private PasswordResetNotifierPort notifier;
    private PasswordRecoveryService service;

    @BeforeEach
    void createService() {
        service = new PasswordRecoveryService(accounts, resets, new AccessRevoker(sessions, resets), tokens, passwords, notifier,
            Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static Account account() {
        return Account.builder().id(ACCOUNT_ID).email(EMAIL).role(Role.CASHIER).status(AccountStatus.ACTIVE).build();
    }

    @Test
    void storesTheDigestAndSendsTheToken() {
        when(accounts.findByEmailForUpdate(EMAIL)).thenReturn(Optional.of(account()));
        when(resets.findByAccount(ACCOUNT_ID)).thenReturn(Optional.empty());
        when(tokens.generate()).thenReturn("token");
        when(tokens.digest("token")).thenReturn("digest");
        service.requestReset(EMAIL);
        verify(resets).save(PasswordReset.issue("digest", ACCOUNT_ID, NOW));
        verify(notifier).sendResetLink(EMAIL, "token");
    }

    @Test
    void unknownAddressAndRepeatedRequestStaySilent() {
        service.requestReset("unknown@example.org");
        when(accounts.findByEmailForUpdate(EMAIL)).thenReturn(Optional.of(account()));
        when(resets.findByAccount(ACCOUNT_ID)).thenReturn(Optional.of(PasswordReset.issue("digest", ACCOUNT_ID, NOW.minusSeconds(30))));
        service.requestReset(EMAIL);
        verifyNoInteractions(notifier, tokens);
    }

    @Test
    void validTokenChangesThePasswordAndEndsSessions() {
        var account = account();
        when(tokens.digest("token")).thenReturn("digest");
        when(resets.findByDigest("digest")).thenReturn(Optional.of(PasswordReset.issue("digest", ACCOUNT_ID, NOW)));
        when(accounts.findForUpdate(ACCOUNT_ID)).thenReturn(Optional.of(account));
        when(passwords.hash("New12345")).thenReturn("hash");
        service.reset("token", "New12345");
        assertThat(account.getPasswordHash()).isEqualTo("hash");
        verify(resets).deleteByAccount(ACCOUNT_ID);
        verify(sessions).closeAll(ACCOUNT_ID);
    }

    @Test
    void expiredTokenIsRejected() {
        when(tokens.digest("token")).thenReturn("digest");
        when(resets.findByDigest("digest")).thenReturn(Optional.of(PasswordReset.issue("digest", ACCOUNT_ID, NOW.minusSeconds(900))));
        assertRejected(IdentityError.INVALID_RESET_TOKEN, () -> service.reset("token", "New12345"));
        verifyNoInteractions(accounts, sessions);
    }
}
