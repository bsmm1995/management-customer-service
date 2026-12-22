package com.managementcustomerservice.identity.application.service;

import com.managementcustomerservice.identity.application.port.in.CustomerAccountUseCase;
import com.managementcustomerservice.identity.application.port.out.AccountRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.PasswordHasherPort;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class CustomerAccountService implements CustomerAccountUseCase {
    private final AccountRepositoryPort accounts;
    private final AccessRevoker access;
    private final PasswordHasherPort passwords;
    private final CurrentUserPort currentUser;

    @Override
    public UUID open(String username, String email, String password) {
        return accounts.save(Account.customer(username, email, passwords.hash(password)));
    }

    @Override
    public void changeEmail(UUID id, String email) {
        currentUser.requireAnyRole(Role.CASHIER);
        var account = accounts.findForUpdate(id).orElseThrow(BusinessException::notFound);
        if (account.getEmail().equals(email)) return;
        account.changeCustomerEmail(email);
        accounts.save(account);
        access.revoke(id);
    }

    @Override
    public void changeAccess(UUID id, boolean allowed) {
        currentUser.requireAnyRole(Role.CASHIER);
        var account = accounts.findForUpdate(id).orElseThrow(BusinessException::notFound);
        account.changeCustomerAccess(allowed);
        accounts.save(account);
        if (!allowed) access.revoke(id);
    }

    @Override
    public void retire(UUID id) {
        currentUser.requireAnyRole(Role.CASHIER);
        accounts.findForUpdate(id).orElseThrow(BusinessException::notFound).requireCustomer();
        access.revoke(id);
        accounts.retire(id);
    }
}
