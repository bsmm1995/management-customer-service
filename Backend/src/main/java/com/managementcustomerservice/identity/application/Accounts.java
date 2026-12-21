package com.managementcustomerservice.identity.application;

import com.managementcustomerservice.identity.application.port.AccountReports;
import com.managementcustomerservice.identity.application.port.AccountRepository;
import com.managementcustomerservice.identity.application.port.PasswordHasher;
import com.managementcustomerservice.identity.application.port.SessionRepository;
import com.managementcustomerservice.identity.application.port.TokenIssuer;
import com.managementcustomerservice.identity.domain.AccountStatus;
import com.managementcustomerservice.identity.domain.IdentityError;
import com.managementcustomerservice.queue.domain.QueueError;
import com.managementcustomerservice.shared.application.DateRange;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.application.port.CurrentActor;
import com.managementcustomerservice.shared.domain.Problem;
import com.managementcustomerservice.shared.domain.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class Accounts {
    private static final Duration SESSION_LIFETIME = Duration.ofMinutes(30);
    private final AccountRepository accountRepository;
    private final SessionRepository sessions;
    private final AccountReports reports;
    private final CurrentActor actor;
    private final PasswordHasher passwords;
    private final TokenIssuer tokens;

    @Transactional(noRollbackFor = Problem.class)
    public Map<String, String> login(String username, String password) {
        actor.audit(CurrentActor.SYSTEM);
        var account = accountRepository.lockAvailable(username);
        boolean valid = passwords.matches(password, account.map(AccountRepository.Credentials::passwordHash).orElse(null));
        if (account.isEmpty() || !valid) {
            account.ifPresent(found -> accountRepository.recordFailure(found.id()));
            throw new Problem(IdentityError.INVALID_CREDENTIALS);
        }
        var user = account.get();
        actor.audit(user.id());
        accountRepository.clearFailures(user.id());
        UUID session = UUID.randomUUID();
        Instant issued = Instant.now();
        Instant expiry = issued.plus(SESSION_LIFETIME);
        sessions.open(session, user.id(), expiry);
        return Map.of("token", tokens.issue(user.id(), user.role(), session, issued, expiry));
    }

    public void logout() {
        sessions.close(actor.session());
    }

    public long createUser(String username, String email, Role role, String password) {
        actor.require(Role.ADMIN, Role.MANAGER);
        boolean approved = actor.role() == Role.ADMIN;
        return accountRepository.insert(username, email, passwords.hash(password), role,
            approved ? AccountStatus.ACTIVE : AccountStatus.PENDING, approved ? actor.id() : null);
    }

    public long registerCustomer(String username, String email, String password) {
        actor.audit(CurrentActor.SYSTEM);
        return accountRepository.insert(username, email, passwords.hash(password), Role.CUSTOMER, AccountStatus.ACTIVE, null);
    }

    public void changeCustomerAccess(long id, boolean allowed) {
        actor.require(Role.CASHIER);
        accountRepository.updateCustomer(id, allowed ? AccountStatus.ACTIVE : AccountStatus.BLOCKED);
        if (!allowed) sessions.revokeAccess(id);
    }

    public void retireCustomer(long id) {
        actor.require(Role.CASHIER);
        accountRepository.retireCustomer(id);
        sessions.revokeAccess(id);
    }

    public void approve(long id) {
        actor.require(Role.ADMIN);
        accountRepository.approve(id, actor.id());
    }

    public void editUser(long id, String username, String email, Role role, AccountStatus status) {
        actor.require(Role.ADMIN);
        boolean removeAssignments = role != Role.CASHIER || status != AccountStatus.ACTIVE;
        if (removeAssignments) ensureNoOpenWork(id);
        accountRepository.updateStaff(id, username, email, role, status);
        sessions.revokeAccess(id);
        if (removeAssignments) accountRepository.removeAssignments(id);
    }

    public void deleteUser(long id) {
        actor.require(Role.ADMIN);
        ensureNoOpenWork(id);
        accountRepository.retireStaff(id);
        sessions.revokeAccess(id);
        accountRepository.removeAssignments(id);
    }

    private void ensureNoOpenWork(long id) {
        accountRepository.lock(id);
        Problem.require(!accountRepository.hasOpenTickets(id), QueueError.OPEN_TICKETS);
    }

    @Transactional(readOnly = true)
    public Page<UserView> users(Search query) {
        actor.require(Role.ADMIN, Role.MANAGER);
        return actor.role() == Role.ADMIN ? accountRepository.allStaff(query) : accountRepository.pendingStaff(query, actor.id());
    }

    @Transactional(readOnly = true)
    public Page<CashierView> cashiers(Search query) {
        actor.require(Role.MANAGER);
        return accountRepository.cashiers(query);
    }

    @Transactional(readOnly = true)
    public Page<MenuItem> menu(Search query) {
        return reports.menu(query, actor.role());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> profile() {
        return reports.profile(actor.id());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dashboard(DateRange range) {
        actor.require(Role.ADMIN);
        return reports.dashboard(range);
    }
}
