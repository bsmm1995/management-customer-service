package com.managementcustomerservice.customer.application.service;

import com.managementcustomerservice.customer.application.dto.view.CustomerView;
import com.managementcustomerservice.customer.application.port.in.CustomerManagementUseCase;
import com.managementcustomerservice.customer.application.port.out.CustomerContractPort;
import com.managementcustomerservice.customer.application.port.out.CustomerRepositoryPort;
import com.managementcustomerservice.customer.domain.model.Customer;
import com.managementcustomerservice.customer.domain.model.CustomerDetails;
import com.managementcustomerservice.customer.domain.model.CustomerStatus;
import com.managementcustomerservice.identity.application.port.in.CustomerAccountUseCase;
import com.managementcustomerservice.queue.application.port.in.TicketIssuanceUseCase;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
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
class CustomerManagementService implements CustomerManagementUseCase {
    private final CustomerRepositoryPort customers;
    private final CustomerContractPort contracts;
    private final CustomerAccountUseCase accounts;
    private final TicketIssuanceUseCase tickets;
    private final CurrentUserPort currentUser;

    @Override
    public UUID create(CustomerDetails details) {
        currentUser.requireAnyRole(Role.CASHIER);
        return customers.save(Customer.register(details, null));
    }

    @Override
    public void update(UUID id, CustomerDetails details) {
        var customer = findForCashier(id);
        customer.update(details);
        customers.save(customer);
        if (customer.hasAccount()) accounts.changeEmail(customer.getAccountId(), details.email());
    }

    @Override
    public void changeStatus(UUID id, CustomerStatus status) {
        var customer = findForCashier(id);
        customer.changeStatus(status, tickets.hasOpenTickets(id));
        customers.save(customer);
        if (customer.hasAccount()) accounts.changeAccess(customer.getAccountId(), customer.isActive());
    }

    @Override
    public void retire(UUID id) {
        var customer = findForCashier(id);
        customer.ensureCanRetire(contracts.hasCurrentContract(id), tickets.hasOpenTickets(id));
        if (customer.hasAccount()) accounts.retire(customer.getAccountId());
        customers.retire(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<CustomerView> search(PageQuery query) {
        currentUser.requireAnyRole(Role.CASHIER);
        return customers.search(query);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerView findByIdentification(String identification) {
        currentUser.requireAnyRole(Role.CASHIER);
        return customers.findByIdentification(identification).orElseThrow(BusinessException::notFound);
    }

    private Customer findForCashier(UUID id) {
        currentUser.requireAnyRole(Role.CASHIER);
        return customers.findForUpdate(id).orElseThrow(BusinessException::notFound);
    }
}
