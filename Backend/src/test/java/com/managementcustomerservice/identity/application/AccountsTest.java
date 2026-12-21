package com.managementcustomerservice.identity.application;

import com.managementcustomerservice.identity.application.port.AccountReports;
import com.managementcustomerservice.identity.application.port.AccountRepository;
import com.managementcustomerservice.identity.application.port.PasswordHasher;
import com.managementcustomerservice.identity.application.port.SessionRepository;
import com.managementcustomerservice.identity.application.port.TokenIssuer;
import com.managementcustomerservice.identity.domain.AccountStatus;
import com.managementcustomerservice.identity.domain.IdentityError;
import com.managementcustomerservice.queue.domain.QueueError;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.application.port.CurrentActor;
import com.managementcustomerservice.shared.domain.Problem;
import com.managementcustomerservice.shared.domain.Role;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountsTest {
    private final AccountRepository repository = mock(AccountRepository.class);
    private final SessionRepository sessions = mock(SessionRepository.class);
    private final AccountReports reports = mock(AccountReports.class);
    private final CurrentActor actor = mock(CurrentActor.class);
    private final PasswordHasher passwords = mock(PasswordHasher.class);
    private final TokenIssuer tokens = mock(TokenIssuer.class);
    private final Accounts accounts = new Accounts(repository, sessions, reports, actor, passwords, tokens);

    @Test
    void validLoginOpensSession() {
        givenAccount();
        when(passwords.matches("Sample123", "hash")).thenReturn(true);
        when(tokens.issue(eq(7L), eq(Role.ADMIN), any(), any(), any())).thenReturn("signed");
        assertEquals("signed", accounts.login("operator1", "Sample123").get("token"));
        verify(repository).clearFailures(7);
        verify(sessions).open(any(), eq(7L), any());
    }

    @Test
    void wrongPasswordIsCountedWithoutOpeningSession() {
        givenAccount();
        assertRejected();
        verify(repository).recordFailure(7);
        verify(sessions, never()).open(any(), anyLong(), any());
    }

    @Test
    void unknownAccountStillChecksAPassword() {
        when(repository.lockAvailable("operator1")).thenReturn(Optional.empty());
        assertRejected();
        verify(passwords).matches("Sample123", null);
        verify(repository, never()).recordFailure(anyLong());
    }

    private void givenAccount() {
        when(repository.lockAvailable("operator1"))
            .thenReturn(Optional.of(new AccountRepository.Credentials(7, "hash", Role.ADMIN)));
    }

    private void assertRejected() {
        assertEquals(IdentityError.INVALID_CREDENTIALS,
            assertThrows(Problem.class, () -> accounts.login("operator1", "Sample123")).error());
    }

    @Test
    void staffProposedByManagerWaitsForApproval() {
        when(actor.id()).thenReturn(5L);
        when(actor.role()).thenReturn(Role.MANAGER, Role.ADMIN);
        accounts.createUser("cashier7", "a@example.org", Role.CASHIER, "Sample123");
        accounts.createUser("cashier8", "b@example.org", Role.CASHIER, "Sample123");
        verify(repository).insert("cashier7", "a@example.org", null, Role.CASHIER, AccountStatus.PENDING, null);
        verify(repository).insert("cashier8", "b@example.org", null, Role.CASHIER, AccountStatus.ACTIVE, 5L);
    }

    @Test
    void managersOnlyListTheirPendingRequests() {
        var query = new Search(0, 10, null);
        when(actor.id()).thenReturn(5L);
        when(actor.role()).thenReturn(Role.MANAGER);
        accounts.users(query);
        verify(repository).pendingStaff(query, 5);
        verify(repository, never()).allStaff(any());
    }

    @Test
    void editingCashierPreservesAssignments() {
        accounts.editUser(7, "cashier7", "new@example.org", Role.CASHIER, AccountStatus.ACTIVE);
        verify(actor).require(Role.ADMIN);
        verify(repository, never()).removeAssignments(7);
        verify(sessions).revokeAccess(7);
    }

    @Test
    void openWorkPreventsRemovalAndRoleChange() {
        when(repository.hasOpenTickets(7)).thenReturn(true);
        assertEquals(QueueError.OPEN_TICKETS, assertThrows(Problem.class, () -> accounts.deleteUser(7)).error());
        assertEquals(QueueError.OPEN_TICKETS, assertThrows(Problem.class, () ->
            accounts.editUser(7, "manager7", "new@example.org", Role.MANAGER, AccountStatus.ACTIVE)).error());
        verify(repository, never()).retireStaff(anyLong());
        verify(repository, never()).updateStaff(anyLong(), any(), any(), any(), any());
    }

    @Test
    void approvalRecordsTheAdministrator() {
        when(actor.id()).thenReturn(5L);
        accounts.approve(7);
        verify(actor).require(Role.ADMIN);
        verify(repository).approve(7, 5);
    }
}
