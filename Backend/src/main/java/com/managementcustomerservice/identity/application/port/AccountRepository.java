package com.managementcustomerservice.identity.application.port;

import com.managementcustomerservice.identity.application.CashierView;
import com.managementcustomerservice.identity.application.UserView;
import com.managementcustomerservice.identity.domain.AccountStatus;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Role;

import java.util.Optional;

public interface AccountRepository {
    record Credentials(long id, String passwordHash, Role role) {
    }

    Optional<Credentials> lockAvailable(String username);

    void recordFailure(long id);

    void clearFailures(long id);

    /**
     * The approver is null for pending staff and self-registered customers.
     */
    long insert(String username, String email, String passwordHash, Role role, AccountStatus status, Long approver);

    void insertAdministratorIfAbsent(String username, String email, String passwordHash);

    void approve(long id, long approver);

    void updateStaff(long id, String username, String email, Role role, AccountStatus status);

    void retireStaff(long id);

    void updateCustomer(long id, AccountStatus status);

    void retireCustomer(long id);

    void lock(long id);

    boolean hasOpenTickets(long id);

    void removeAssignments(long id);

    Page<UserView> allStaff(Search query);

    Page<UserView> pendingStaff(Search query, long creator);

    Page<CashierView> cashiers(Search query);
}
