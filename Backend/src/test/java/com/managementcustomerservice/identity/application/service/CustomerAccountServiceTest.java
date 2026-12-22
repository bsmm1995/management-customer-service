package com.managementcustomerservice.identity.application.service;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.managementcustomerservice.identity.application.port.out.AccountRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.PasswordHasherPort;
import com.managementcustomerservice.identity.application.port.out.PasswordResetRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.SessionRepositoryPort;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class CustomerAccountServiceTest {
    private static final UUID ACCOUNT_ID = UUID.randomUUID();
    @Mock
    private AccountRepositoryPort accounts;
    @Mock
    private SessionRepositoryPort sessions;
    @Mock
    private PasswordResetRepositoryPort resets;
    @Mock
    private PasswordHasherPort passwords;
    @Mock
    private CurrentUserPort currentUser;
    @Captor
    private ArgumentCaptor<Account> saved;
    private CustomerAccountService service;

    @BeforeEach
    void createService() {
        service = new CustomerAccountService(accounts, new AccessRevoker(sessions, resets), passwords, currentUser);
    }

    private void storeAccount(Role role, AccountStatus status) {
        var account = Account.builder().id(ACCOUNT_ID).role(role).status(status).build();
        when(accounts.findForUpdate(ACCOUNT_ID)).thenReturn(Optional.of(account));
    }

    @Test
    void newLoginStoresTheHashAndTheCustomerRole() {
        when(passwords.hash("Secret123")).thenReturn("hash");
        service.open("customer01", "ana@example.org", "Secret123");
        verify(accounts).save(saved.capture());
        assertThat(saved.getValue()).extracting(Account::getPasswordHash, Account::getRole, Account::getStatus)
            .containsExactly("hash", Role.CUSTOMER, AccountStatus.ACTIVE);
    }

    @Test
    void newEmailReplacesTheRecoveryAddressAndCancelsPendingLinks() {
        var account = Account.builder().id(ACCOUNT_ID).role(Role.CUSTOMER).email("old@example.org").build();
        when(accounts.findForUpdate(ACCOUNT_ID)).thenReturn(Optional.of(account));
        service.changeEmail(ACCOUNT_ID, "old@example.org");
        verify(accounts, never()).save(any());
        service.changeEmail(ACCOUNT_ID, "new@example.org");
        verify(accounts).save(saved.capture());
        assertThat(saved.getValue().getEmail()).isEqualTo("new@example.org");
        verify(resets).deleteByAccount(ACCOUNT_ID);
        verify(sessions).closeAll(ACCOUNT_ID);
    }

    @Test
    void suspensionBlocksTheAccountAndEndsItsSessions() {
        storeAccount(Role.CUSTOMER, AccountStatus.ACTIVE);
        service.changeAccess(ACCOUNT_ID, false);
        verify(accounts).save(saved.capture());
        assertThat(saved.getValue().getStatus()).isEqualTo(AccountStatus.BLOCKED);
        verify(sessions).closeAll(ACCOUNT_ID);
        verify(resets).deleteByAccount(ACCOUNT_ID);
    }

    @Test
    void reactivationKeepsSessionsUntouched() {
        storeAccount(Role.CUSTOMER, AccountStatus.BLOCKED);
        service.changeAccess(ACCOUNT_ID, true);
        verify(accounts).save(saved.capture());
        assertThat(saved.getValue().getStatus()).isEqualTo(AccountStatus.ACTIVE);
        verifyNoInteractions(sessions, resets);
    }

    @Test
    void retirementEndsSessionsAndHidesTheAccount() {
        storeAccount(Role.CUSTOMER, AccountStatus.ACTIVE);
        service.retire(ACCOUNT_ID);
        verify(sessions).closeAll(ACCOUNT_ID);
        verify(accounts).retire(ACCOUNT_ID);
    }

    @Test
    void staffAccountsAreOutOfReach() {
        storeAccount(Role.ADMIN, AccountStatus.ACTIVE);
        assertRejected(CommonError.RESOURCE_NOT_FOUND, () -> service.changeAccess(ACCOUNT_ID, false));
        assertRejected(CommonError.RESOURCE_NOT_FOUND, () -> service.retire(ACCOUNT_ID));
        verify(accounts, never()).save(any());
        verify(accounts, never()).retire(any());
        verifyNoInteractions(sessions);
    }

    @Test
    void accessChangesNeedACashier() {
        doThrow(new BusinessException(CommonError.ACCESS_DENIED)).when(currentUser).requireAnyRole(Role.CASHIER);
        assertRejected(CommonError.ACCESS_DENIED, () -> service.changeAccess(ACCOUNT_ID, false));
        assertRejected(CommonError.ACCESS_DENIED, () -> service.retire(ACCOUNT_ID));
        verifyNoInteractions(accounts);
    }
}
