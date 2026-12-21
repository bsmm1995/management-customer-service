package com.managementcustomerservice.identity.adapter.outbound.persistence;

import com.managementcustomerservice.identity.application.CashierView;
import com.managementcustomerservice.identity.application.UserView;
import com.managementcustomerservice.identity.application.port.AccountRepository;
import com.managementcustomerservice.identity.domain.AccountStatus;
import com.managementcustomerservice.identity.domain.LoginAttempts;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Database;
import com.managementcustomerservice.shared.adapter.outbound.persistence.EntityStore;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Filter;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Problem;
import com.managementcustomerservice.shared.domain.Role;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

@Repository
@RequiredArgsConstructor
class JpaAccounts implements AccountRepository {
    private static final String USERNAME = "e.username";
    private static final Set<Role> STAFF = Set.of(Role.CASHIER, Role.MANAGER);
    private final EntityStore store;
    private final Database db;
    private final StaffEntityMapper mapper;

    @Override
    public Optional<Credentials> lockAvailable(String username) {
        var filter = Filter.active().and("lower(e.username) = lower(:username)", "username", username)
            .and("e.status = :status", "status", AccountStatus.ACTIVE);
        return store.first(StaffEntity.class, filter, LockModeType.PESSIMISTIC_WRITE)
            .filter(staff -> !staff.getAttempts().isLocked(Instant.now()))
            .map(staff -> new Credentials(staff.getId(), staff.getPasswordHash(), staff.getRole()));
    }

    @Override
    public void recordFailure(long id) {
        var staff = locked(id);
        staff.setAttempts(staff.getAttempts().fail(Instant.now()));
        store.save();
    }

    @Override
    public void clearFailures(long id) {
        locked(id).setAttempts(LoginAttempts.NONE);
        store.save();
    }

    @Override
    public long insert(String username, String email, String passwordHash, Role role, AccountStatus status, Long approver) {
        var staff = new StaffEntity();
        staff.setUsername(username);
        staff.setEmail(email);
        staff.setPasswordHash(passwordHash);
        staff.setRole(role);
        staff.setStatus(status);
        if (approver != null) staff.approve(store.reference(StaffEntity.class, approver));
        return store.insert(staff);
    }

    @Override
    public void insertAdministratorIfAbsent(String username, String email, String passwordHash) {
        db.update("""
            insert into staff(username,email,password_hash,role,status)
            values(?,?,?,'ADMIN','ACTIVE') on conflict do nothing
            """, username, email, passwordHash);
    }

    @Override
    public void approve(long id, long approver) {
        var staff = locked(id, account -> account.getStatus() == AccountStatus.PENDING);
        staff.approve(store.reference(StaffEntity.class, approver));
        store.save();
    }

    @Override
    public void updateStaff(long id, String username, String email, Role role, AccountStatus status) {
        var staff = locked(id, account -> STAFF.contains(account.getRole()) && account.getStatus() != AccountStatus.PENDING);
        staff.setUsername(username);
        staff.setEmail(email);
        staff.setRole(role);
        staff.setStatus(status);
        store.save();
    }

    @Override
    public void retireStaff(long id) {
        store.retire(locked(id, account -> STAFF.contains(account.getRole())));
    }

    @Override
    public void updateCustomer(long id, AccountStatus status) {
        locked(id, account -> account.getRole() == Role.CUSTOMER).setStatus(status);
        store.save();
    }

    @Override
    public void retireCustomer(long id) {
        store.retire(locked(id, account -> account.getRole() == Role.CUSTOMER));
    }

    @Override
    public void lock(long id) {
        locked(id);
    }

    @Override
    public boolean hasOpenTickets(long id) {
        return db.exists("""
            select exists(select 1 from tickets where cashier_id=? and deleted_at is null
            and status in ('WAITING','IN_PROGRESS'))
            """, id);
    }

    @Override
    public void removeAssignments(long id) {
        db.update("delete from assignments where cashier_id=?", id);
    }

    @Override
    public Page<UserView> allStaff(Search query) {
        return users(query, staff(query));
    }

    @Override
    public Page<UserView> pendingStaff(Search query, long creator) {
        return users(query, staff(query).and("e.status = :status", "status", AccountStatus.PENDING)
            .and("e.createdBy = :creator", "creator", creator));
    }

    @Override
    public Page<CashierView> cashiers(Search query) {
        var filter = Filter.active().matching(USERNAME, query).and("e.role = :role", "role", Role.CASHIER)
            .and("e.status = :status", "status", AccountStatus.ACTIVE);
        return store.page(StaffEntity.class, filter, query, mapper::toCashier);
    }

    private static Filter staff(Search query) {
        return Filter.active().matching(USERNAME, query).and("e.role in :roles", "roles", STAFF);
    }

    private Page<UserView> users(Search query, Filter filter) {
        return store.page(StaffEntity.class, "left join fetch e.approvedBy", filter, query, mapper::toUser);
    }

    private StaffEntity locked(long id) {
        return store.locked(StaffEntity.class, id);
    }

    private StaffEntity locked(long id, Predicate<StaffEntity> allowed) {
        var staff = locked(id);
        if (!allowed.test(staff)) throw Problem.missing();
        return staff;
    }
}
