package com.managementcustomerservice.billing.application.service;

import com.managementcustomerservice.billing.application.port.in.PaymentMethodUseCase;
import com.managementcustomerservice.billing.application.port.out.ContractRepositoryPort;
import com.managementcustomerservice.billing.application.port.out.PaymentMethodRepositoryPort;
import com.managementcustomerservice.billing.domain.exception.BillingError;
import com.managementcustomerservice.billing.domain.model.PaymentMethod;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class PaymentMethodService implements PaymentMethodUseCase {
    private final PaymentMethodRepositoryPort methods;
    private final ContractRepositoryPort contracts;
    private final CurrentUserPort currentUser;
    private final Clock clock;

    @Override
    public UUID create(String name) {
        currentUser.requireAnyRole(Role.ADMIN);
        return methods.save(new PaymentMethod(null, name));
    }

    @Override
    public void rename(UUID id, String name) {
        currentUser.requireAnyRole(Role.ADMIN);
        methods.lock(id);
        methods.save(new PaymentMethod(id, name));
    }

    @Override
    public void retire(UUID id) {
        currentUser.requireAnyRole(Role.ADMIN);
        methods.lock(id);
        BusinessException.require(!contracts.existsCurrentForMethod(id, LocalDate.now(clock)), BillingError.CATALOG_IN_USE);
        methods.retire(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<PaymentMethod> list(PageQuery query) {
        return methods.search(query);
    }
}
