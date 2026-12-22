package com.managementcustomerservice.identity.application.service;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.managementcustomerservice.identity.application.dto.command.CreateStaffCommand;
import com.managementcustomerservice.identity.application.dto.command.UpdateStaffCommand;
import com.managementcustomerservice.identity.application.port.out.AccountRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.CashierWorkPort;
import com.managementcustomerservice.identity.application.port.out.PasswordHasherPort;
import com.managementcustomerservice.identity.application.port.out.PasswordResetRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.SessionRepositoryPort;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class StaffManagementServiceTest {
    private static final UUID ADMINISTRATOR = UUID.randomUUID();
    private static final UUID MANAGER = UUID.randomUUID();
    private static final UUID CASHIER = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2030-01-01T10:00:00Z");
    @Mock
    private AccountRepositoryPort accounts;
    @Mock
    private CashierWorkPort cashierWork;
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
    private StaffManagementService service;

    @BeforeEach
    void createService() {
        service = new StaffManagementService(accounts, cashierWork, new AccessRevoker(sessions, resets), passwords,
            currentUser, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static Account cashier(AccountStatus status) {
        return Account.builder().id(CASHIER).role(Role.CASHIER).status(status).build();
    }

    @Test
    void administratorCreatesApprovedStaffAndManagerPendingStaff() {
        var command = new CreateStaffCommand("cashier01", "c@example.org", Role.CASHIER, "Secret123");
        when(currentUser.role()).thenReturn(Role.ADMIN, Role.MANAGER);
        when(currentUser.id()).thenReturn(ADMINISTRATOR);
        service.create(command);
        service.create(command);
        verify(accounts, times(2)).save(saved.capture());
        assertThat(saved.getAllValues()).extracting(Account::getStatus)
            .containsExactly(AccountStatus.ACTIVE, AccountStatus.PENDING);
        assertThat(saved.getAllValues()).extracting(Account::getApproverId).containsExactly(ADMINISTRATOR, null);
    }

    @Test
    void blockingACashierWithOpenTicketsIsRejected() {
        when(accounts.findForUpdate(CASHIER)).thenReturn(Optional.of(cashier(AccountStatus.ACTIVE)));
        when(cashierWork.hasOpenTickets(CASHIER)).thenReturn(true);
        var command = new UpdateStaffCommand("cashier01", "c@example.org", Role.CASHIER, AccountStatus.BLOCKED);
        assertRejected(CommonError.OPEN_TICKETS, () -> service.update(CASHIER, command));
        verify(accounts, never()).save(any());
    }

    @Test
    void updatedStaffMustSignInAgain() {
        when(accounts.findForUpdate(CASHIER)).thenReturn(Optional.of(cashier(AccountStatus.ACTIVE)));
        service.update(CASHIER, new UpdateStaffCommand("cashier01", "c@example.org", Role.CASHIER, AccountStatus.ACTIVE));
        verify(sessions).closeAll(CASHIER);
        verify(cashierWork, never()).releaseAssignments(CASHIER);
    }

    @Test
    void retiringReleasesRegistersAndAccess() {
        when(accounts.findForUpdate(CASHIER)).thenReturn(Optional.of(cashier(AccountStatus.ACTIVE)));
        service.retire(CASHIER);
        verify(cashierWork).releaseAssignments(CASHIER);
        verify(sessions).closeAll(CASHIER);
        verify(accounts).retire(CASHIER);
    }

    @Test
    void customersAreNotManagedAsStaff() {
        when(accounts.findForUpdate(CASHIER)).thenReturn(Optional.of(Account.customer("customer01", "c@example.org", "hash")));
        assertRejected(CommonError.RESOURCE_NOT_FOUND, () -> service.retire(CASHIER));
        assertRejected(CommonError.RESOURCE_NOT_FOUND, () -> service.approve(CASHIER));
    }

    @Test
    void managerOnlySeesOwnRequests() {
        var query = new PageQuery(0, 10);
        when(currentUser.role()).thenReturn(Role.MANAGER);
        when(currentUser.id()).thenReturn(MANAGER);
        service.list(query);
        verify(accounts).findPendingStaff(query, MANAGER);
        verify(accounts, never()).findStaff(any());
    }
}
