package com.managementcustomerservice.identity.application.service;

import com.managementcustomerservice.identity.application.dto.command.CreateStaffCommand;
import com.managementcustomerservice.identity.application.dto.command.UpdateStaffCommand;
import com.managementcustomerservice.identity.application.dto.view.CashierView;
import com.managementcustomerservice.identity.application.dto.view.UserView;
import com.managementcustomerservice.identity.application.port.in.StaffManagementUseCase;
import com.managementcustomerservice.identity.application.port.out.AccountRepositoryPort;
import com.managementcustomerservice.identity.application.port.out.CashierWorkPort;
import com.managementcustomerservice.identity.application.port.out.PasswordHasherPort;
import com.managementcustomerservice.identity.domain.model.Account;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class StaffManagementService implements StaffManagementUseCase {
    private final AccountRepositoryPort accounts;
    private final CashierWorkPort cashierWork;
    private final AccessRevoker access;
    private final PasswordHasherPort passwords;
    private final CurrentUserPort currentUser;
    private final Clock clock;

    @Override
    public UUID create(CreateStaffCommand command) {
        currentUser.requireAnyRole(Role.ADMIN, Role.MANAGER);
        var account = Account.proposedStaff(command.username(), command.email(), passwords.hash(command.password()),
            command.role());
        if (currentUser.role() == Role.ADMIN) account.approve(currentUser.id(), clock.instant());
        return accounts.save(account);
    }

    @Override
    public void update(UUID id, UpdateStaffCommand command) {
        currentUser.requireAnyRole(Role.ADMIN);
        var account = findStaff(id);
        account.updateStaff(command.username(), command.email(), command.role(), command.status());
        if (!account.canServeRegisters()) releaseRegisters(id);
        accounts.save(account);
        access.revoke(id);
    }

    @Override
    public void approve(UUID id) {
        currentUser.requireAnyRole(Role.ADMIN);
        var account = findStaff(id);
        account.approve(currentUser.id(), clock.instant());
        accounts.save(account);
    }

    @Override
    public void retire(UUID id) {
        currentUser.requireAnyRole(Role.ADMIN);
        findStaff(id);
        releaseRegisters(id);
        access.revoke(id);
        accounts.retire(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<UserView> list(PageQuery query) {
        currentUser.requireAnyRole(Role.ADMIN, Role.MANAGER);
        return currentUser.role() == Role.ADMIN ? accounts.findStaff(query)
            : accounts.findPendingStaff(query, currentUser.id());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<CashierView> listCashiers(PageQuery query) {
        currentUser.requireAnyRole(Role.MANAGER);
        return accounts.findActiveCashiers(query);
    }

    private Account findStaff(UUID id) {
        var account = accounts.findForUpdate(id).orElseThrow(BusinessException::notFound);
        account.requireStaff();
        return account;
    }

    private void releaseRegisters(UUID id) {
        BusinessException.require(!cashierWork.hasOpenTickets(id), CommonError.OPEN_TICKETS);
        cashierWork.releaseAssignments(id);
    }
}
