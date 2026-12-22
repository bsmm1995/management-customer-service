package com.managementcustomerservice.identity.domain.model;

import static com.managementcustomerservice.shared.domain.BusinessAssertions.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;

import com.managementcustomerservice.identity.domain.exception.IdentityError;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.domain.model.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Instant;
import java.util.UUID;

class AccountRulesTest {
    private static final UUID ACCOUNT_ID = UUID.randomUUID();
    private static final UUID APPROVER = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2030-01-01T10:00:00Z");

    private static Account staff(AccountStatus status) {
        return Account.builder().id(ACCOUNT_ID).username("cashier01").email("c@example.org").passwordHash("hash")
            .role(Role.CASHIER).status(status).build();
    }

    @Test
    void proposedStaffWaitsForApproval() {
        var account = Account.proposedStaff("cashier01", "c@example.org", "hash", Role.CASHIER);
        assertThat(account.isActive()).isFalse();
        account.approve(APPROVER, NOW);
        assertThat(account.isActive()).isTrue();
        assertThat(account.getApproverId()).isEqualTo(APPROVER);
        assertThat(account.getApprovedAt()).isEqualTo(NOW);
        assertRejected(IdentityError.INVALID_ACCOUNT_STATE, () -> account.approve(UUID.randomUUID(), NOW));
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"ADMIN", "CUSTOMER"})
    void privilegedOrCustomerRolesCannotBeProposed(Role role) {
        assertRejected(CommonError.VALIDATION_FAILED, () -> Account.proposedStaff("someone01", "s@example.org", "hash", role));
    }

    @Test
    void updateReplacesTheEditableData() {
        var account = staff(AccountStatus.ACTIVE);
        account.updateStaff("manager01", "m@example.org", Role.MANAGER, AccountStatus.BLOCKED);
        assertThat(account).extracting(Account::getUsername, Account::getEmail, Account::getRole, Account::getStatus)
            .containsExactly("manager01", "m@example.org", Role.MANAGER, AccountStatus.BLOCKED);
        assertThat(account.canServeRegisters()).isFalse();
    }

    @Test
    void updateNeverApprovesOrEscalates() {
        assertRejected(IdentityError.INVALID_ACCOUNT_STATE,
            () -> staff(AccountStatus.PENDING).updateStaff("cashier01", "c@example.org", Role.CASHIER, AccountStatus.ACTIVE));
        assertRejected(CommonError.VALIDATION_FAILED,
            () -> staff(AccountStatus.ACTIVE).updateStaff("cashier01", "c@example.org", Role.ADMIN, AccountStatus.ACTIVE));
        assertRejected(CommonError.VALIDATION_FAILED,
            () -> staff(AccountStatus.ACTIVE).updateStaff("cashier01", "c@example.org", Role.CASHIER, AccountStatus.PENDING));
        assertRejected(CommonError.RESOURCE_NOT_FOUND, () -> Account.customer("customer01", "c@example.org", "hash")
            .updateStaff("cashier01", "c@example.org", Role.CASHIER, AccountStatus.ACTIVE));
    }

    @Test
    void onlyActiveCashiersServeRegisters() {
        assertThat(staff(AccountStatus.ACTIVE).canServeRegisters()).isTrue();
        assertThat(staff(AccountStatus.BLOCKED).canServeRegisters()).isFalse();
        assertThat(Account.customer("customer01", "c@example.org", "hash").canServeRegisters()).isFalse();
    }

    @Test
    void customerAccessFollowsTheCustomerState() {
        var account = Account.customer("customer01", "c@example.org", "hash");
        assertThat(account.isActive()).isTrue();
        account.changeCustomerAccess(false);
        assertThat(account.getStatus()).isEqualTo(AccountStatus.BLOCKED);
        account.changeCustomerAccess(true);
        assertThat(account.isActive()).isTrue();
        assertRejected(CommonError.RESOURCE_NOT_FOUND, () -> staff(AccountStatus.ACTIVE).changeCustomerAccess(false));
    }

    @Test
    void fifthFailureLocksForTenMinutes() {
        var account = staff(AccountStatus.ACTIVE);
        for (int i = 0; i < 4; i++) account.recordFailedLogin(NOW);
        assertThat(account.canSignIn(NOW)).isTrue();
        account.recordFailedLogin(NOW);
        assertThat(account.canSignIn(NOW)).isFalse();
        assertThat(account.canSignIn(NOW.plusSeconds(599))).isFalse();
        assertThat(account.canSignIn(NOW.plusSeconds(600))).isTrue();
        assertThat(account.getAttempts().failures()).isZero();
    }

    @Test
    void successOrNewPasswordClearsFailures() {
        var account = staff(AccountStatus.ACTIVE);
        account.recordFailedLogin(NOW);
        account.recordSuccessfulLogin();
        assertThat(account.getAttempts()).isEqualTo(LoginAttempts.NONE);
        account.recordFailedLogin(NOW);
        account.changePassword("other");
        assertThat(account.getAttempts()).isEqualTo(LoginAttempts.NONE);
        assertThat(account.getPasswordHash()).isEqualTo("other");
    }

    @Test
    void blockedAccountCannotSignIn() {
        assertThat(staff(AccountStatus.BLOCKED).canSignIn(NOW)).isFalse();
    }

    @Test
    void resetLinkExpiresAndLimitsRepetition() {
        var reset = PasswordReset.issue("digest", ACCOUNT_ID, NOW);
        assertThat(reset.isValid(NOW.plusSeconds(899))).isTrue();
        assertThat(reset.isValid(NOW.plusSeconds(900))).isFalse();
        assertThat(reset.blocksNewRequest(NOW.plusSeconds(59))).isTrue();
        assertThat(reset.blocksNewRequest(NOW.plusSeconds(60))).isFalse();
    }
}
