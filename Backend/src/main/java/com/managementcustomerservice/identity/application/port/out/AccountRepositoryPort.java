package com.managementcustomerservice.identity.application.port.out;

import com.managementcustomerservice.identity.application.dto.view.CashierView;
import com.managementcustomerservice.identity.application.dto.view.UserView;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.Optional;

public interface AccountRepositoryPort {
    Optional<Account> findForUpdate(long id);

    Optional<Account> findByUsernameForUpdate(String username);

    Optional<Account> findByEmailForUpdate(String email);

    boolean administratorExists();

    long save(Account account);

    void retire(long id);

    PageResult<UserView> findStaff(PageQuery query);

    PageResult<UserView> findPendingStaff(PageQuery query, long creator);

    PageResult<CashierView> findActiveCashiers(PageQuery query);
}
