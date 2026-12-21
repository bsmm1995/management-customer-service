package com.managementcustomerservice.identity.adapter.outbound.persistence;

import com.managementcustomerservice.identity.domain.AccountStatus;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Database;
import com.managementcustomerservice.shared.adapter.outbound.persistence.EntityStore;
import com.managementcustomerservice.shared.domain.CommonError;
import com.managementcustomerservice.shared.domain.Problem;
import com.managementcustomerservice.shared.domain.Role;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class JpaAccountsTest {
    private final EntityStore store = mock(EntityStore.class);
    private final JpaAccounts accounts = new JpaAccounts(store, mock(Database.class), Mappers.getMapper(StaffEntityMapper.class));
    private final StaffEntity staff = new StaffEntity();
    private final StaffEntity administrator = new StaffEntity();

    @BeforeEach
    void storedAccounts() {
        when(store.locked(StaffEntity.class, 1)).thenReturn(staff);
        when(store.reference(StaffEntity.class, 9)).thenReturn(administrator);
        staff.setRole(Role.CASHIER);
        staff.setStatus(AccountStatus.PENDING);
    }

    @Test
    void approvalKeepsApproverAndTime() {
        accounts.approve(1, 9);
        assertEquals(AccountStatus.ACTIVE, staff.getStatus());
        assertSame(administrator, staff.getApprovedBy());
        assertNotNull(staff.getApprovedAt());
        assertMissing(() -> accounts.approve(1, 9));
    }

    @Test
    void pendingStaffAndOtherRolesCannotBeEdited() {
        assertMissing(() -> accounts.updateStaff(1, "cashier7", "a@example.org", Role.CASHIER, AccountStatus.ACTIVE));
        assertMissing(() -> accounts.updateCustomer(1, AccountStatus.BLOCKED));
        staff.setRole(Role.ADMIN);
        assertMissing(() -> accounts.retireStaff(1));
        verify(store, never()).retire(any());
    }

    @Test
    void fifthFailureLocksTheAccount() {
        when(store.first(eq(StaffEntity.class), any(), any())).thenReturn(Optional.of(staff));
        for (int i = 0; i < 4; i++) accounts.recordFailure(1);
        assertNull(staff.getLockedUntil());
        accounts.recordFailure(1);
        assertTrue(staff.getLockedUntil().isAfter(Instant.now()));
        assertTrue(accounts.lockAvailable("cashier7").isEmpty());
    }

    private static void assertMissing(Executable change) {
        assertEquals(CommonError.RESOURCE_NOT_FOUND, assertThrows(Problem.class, change).error());
    }
}
