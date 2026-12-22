package com.managementcustomerservice.billing.application.service;

import com.managementcustomerservice.billing.application.dto.view.ContractView;
import com.managementcustomerservice.billing.application.port.in.ContractUseCase;
import com.managementcustomerservice.billing.application.port.out.ContractRepositoryPort;
import com.managementcustomerservice.billing.application.port.out.PaymentMethodRepositoryPort;
import com.managementcustomerservice.billing.application.port.out.ServicePlanRepositoryPort;
import com.managementcustomerservice.billing.domain.model.Contract;
import com.managementcustomerservice.billing.domain.model.ContractTerms;
import com.managementcustomerservice.customer.application.port.in.CustomerDirectoryUseCase;
import com.managementcustomerservice.queue.application.port.in.TicketCompletionUseCase;
import com.managementcustomerservice.queue.domain.model.TicketType;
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

@Service
@Transactional
@RequiredArgsConstructor
class ContractService implements ContractUseCase {
    private final ContractRepositoryPort contracts;
    private final ServicePlanRepositoryPort plans;
    private final PaymentMethodRepositoryPort methods;
    private final CustomerDirectoryUseCase customers;
    private final TicketCompletionUseCase tickets;
    private final CurrentUserPort currentUser;
    private final Clock clock;

    @Override
    public long sign(long ticketId, ContractTerms terms) {
        currentUser.requireAnyRole(Role.CASHIER);
        var contract = Contract.sign(terms, today());
        tickets.complete(ticketId, TicketType.SUBSCRIPTION, terms.customerId());
        customers.requireActive(terms.customerId());
        plans.requireAvailable(terms.serviceId());
        methods.requireAvailable(terms.methodId());
        return contracts.save(contract);
    }

    @Override
    public long changePlan(long id, long ticketId, long serviceId) {
        var contract = findForCashier(id);
        var renewal = contract.renewWith(serviceId, today());
        tickets.complete(ticketId, TicketType.CHANGE_PLAN, contract.getCustomerId());
        plans.requireAvailable(serviceId);
        contracts.save(contract);
        return contracts.save(renewal);
    }

    @Override
    public void changePaymentMethod(long id, long ticketId, long methodId) {
        var contract = findForCashier(id);
        contract.changePaymentMethod(methodId, today());
        tickets.complete(ticketId, TicketType.CHANGE_METHOD, contract.getCustomerId());
        methods.requireAvailable(methodId);
        contracts.save(contract);
    }

    @Override
    public void cancel(long id, long ticketId) {
        var contract = findForCashier(id);
        contract.cancel(today());
        tickets.complete(ticketId, TicketType.CANCELLATION, contract.getCustomerId());
        contracts.save(contract);
    }

    @Override
    public void archive(long id) {
        currentUser.requireAnyRole(Role.ADMIN);
        find(id).ensureCanArchive(today());
        contracts.retire(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<ContractView> list(PageQuery query, Long customerId) {
        currentUser.requireAnyRole(Role.CASHIER, Role.ADMIN);
        return contracts.search(query, customerId);
    }

    private Contract findForCashier(long id) {
        currentUser.requireAnyRole(Role.CASHIER);
        return find(id);
    }

    private Contract find(long id) {
        return contracts.findForUpdate(id).orElseThrow(BusinessException::notFound);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
