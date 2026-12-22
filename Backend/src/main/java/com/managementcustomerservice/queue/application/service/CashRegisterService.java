package com.managementcustomerservice.queue.application.service;

import com.managementcustomerservice.identity.application.port.in.StaffDirectoryUseCase;
import com.managementcustomerservice.queue.application.dto.view.CashRegisterView;
import com.managementcustomerservice.queue.application.port.in.CashRegisterUseCase;
import com.managementcustomerservice.queue.application.port.out.CashRegisterRepositoryPort;
import com.managementcustomerservice.queue.application.port.out.QueueQueryPort;
import com.managementcustomerservice.queue.application.port.out.TicketRepositoryPort;
import com.managementcustomerservice.queue.domain.model.CashRegister;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class CashRegisterService implements CashRegisterUseCase {
    private final CashRegisterRepositoryPort registers;
    private final TicketRepositoryPort tickets;
    private final QueueQueryPort queries;
    private final StaffDirectoryUseCase staff;
    private final CurrentUserPort currentUser;

    @Override
    public UUID create(String name) {
        currentUser.requireAnyRole(Role.ADMIN);
        return registers.save(CashRegister.named(name));
    }

    @Override
    public void rename(UUID id, String name) {
        currentUser.requireAnyRole(Role.ADMIN);
        var register = find(id);
        register.rename(name);
        registers.save(register);
    }

    @Override
    public void retire(UUID id) {
        currentUser.requireAnyRole(Role.ADMIN);
        var register = find(id);
        register.ensureCanRetire(occupantOf(register), tickets.hasOpenTicketsForRegister(id));
        register.vacate();
        registers.save(register);
        registers.retire(id);
    }

    @Override
    public void assignCashier(UUID id, UUID cashierId) {
        currentUser.requireAnyRole(Role.MANAGER);
        staff.requireActiveCashier(cashierId);
        var register = find(id);
        register.assign(cashierId);
        registers.save(register);
    }

    @Override
    public void releaseCashier(UUID id, UUID cashierId) {
        currentUser.requireAnyRole(Role.MANAGER);
        var register = find(id);
        register.release(cashierId, occupantOf(register), servingCashierAt(id));
        registers.save(register);
    }

    @Override
    public void open(UUID id) {
        currentUser.requireAnyRole(Role.CASHIER);
        var register = find(id);
        register.open(currentUser.sessionId(), currentUser.id(), occupantOf(register), servingCashierAt(id));
        registers.save(register);
    }

    @Override
    public void close(UUID id) {
        currentUser.requireAnyRole(Role.CASHIER);
        var register = find(id);
        register.close(currentUser.sessionId(), servingCashierAt(id) != null);
        registers.save(register);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<CashRegisterView> list(PageQuery query) {
        currentUser.requireAnyRole(Role.ADMIN, Role.MANAGER, Role.CASHIER);
        return queries.findRegisters(query, currentUser.id(), currentUser.sessionId());
    }

    private CashRegister find(UUID id) {
        return registers.findForUpdate(id).orElseThrow(BusinessException::notFound);
    }

    private UUID occupantOf(CashRegister register) {
        return Optional.ofNullable(register.getSessionId()).flatMap(staff::findSessionOwner).orElse(null);
    }

    private UUID servingCashierAt(UUID registerId) {
        return tickets.findServingCashier(registerId).orElse(null);
    }
}
