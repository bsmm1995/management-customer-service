package com.managementcustomerservice.identity.domain.model;

import com.managementcustomerservice.identity.domain.exception.IdentityError;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.domain.model.Role;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder(access = AccessLevel.PUBLIC)
public class Account {
    private final UUID id;
    private String username;
    private String email;
    private String passwordHash;
    private Role role;
    private AccountStatus status;
    @Builder.Default
    private LoginAttempts attempts = LoginAttempts.NONE;
    private UUID approverId;
    private Instant approvedAt;

    public static Account customer(String username, String email, String passwordHash) {
        return builder().username(username).email(email).passwordHash(passwordHash)
            .role(Role.CUSTOMER).status(AccountStatus.ACTIVE).build();
    }

    /**
     * Staff proposed by a manager stay pending until an administrator approves them.
     */
    public static Account proposedStaff(String username, String email, String passwordHash, Role role) {
        BusinessException.require(role.isStaff(), CommonError.VALIDATION_FAILED);
        return builder().username(username).email(email).passwordHash(passwordHash)
            .role(role).status(AccountStatus.PENDING).build();
    }

    public void approve(UUID approver, Instant now) {
        BusinessException.require(status == AccountStatus.PENDING, IdentityError.INVALID_ACCOUNT_STATE);
        status = AccountStatus.ACTIVE;
        approverId = approver;
        approvedAt = now;
    }

    public void updateStaff(String newUsername, String newEmail, Role newRole, AccountStatus newStatus) {
        requireStaff();
        BusinessException.require(newRole.isStaff() && newStatus != AccountStatus.PENDING, CommonError.VALIDATION_FAILED);
        BusinessException.require(status != AccountStatus.PENDING, IdentityError.INVALID_ACCOUNT_STATE);
        username = newUsername;
        email = newEmail;
        role = newRole;
        status = newStatus;
    }

    public void changeCustomerAccess(boolean allowed) {
        requireCustomer();
        status = allowed ? AccountStatus.ACTIVE : AccountStatus.BLOCKED;
    }

    public void changePassword(String newHash) {
        passwordHash = newHash;
        attempts = LoginAttempts.NONE;
    }

    public void changeCustomerEmail(String newEmail) {
        requireCustomer();
        email = newEmail;
    }

    public void recordFailedLogin(Instant now) {
        attempts = attempts.fail(now);
    }

    public void recordSuccessfulLogin() {
        attempts = LoginAttempts.NONE;
    }

    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }

    public boolean canSignIn(Instant now) {
        return isActive() && !attempts.isLocked(now);
    }

    public boolean canServeRegisters() {
        return role == Role.CASHIER && isActive();
    }

    public void requireStaff() {
        BusinessException.require(role.isStaff(), CommonError.RESOURCE_NOT_FOUND);
    }

    public void requireCustomer() {
        BusinessException.require(role == Role.CUSTOMER, CommonError.RESOURCE_NOT_FOUND);
    }
}
