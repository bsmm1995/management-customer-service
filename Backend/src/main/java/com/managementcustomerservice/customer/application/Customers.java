package com.managementcustomerservice.customer.application;

import com.managementcustomerservice.billing.domain.BillingError;
import com.managementcustomerservice.customer.application.port.CustomerRepository;
import com.managementcustomerservice.customer.domain.CustomerStatus;
import com.managementcustomerservice.identity.application.Accounts;
import com.managementcustomerservice.queue.application.port.Counters;
import com.managementcustomerservice.queue.domain.QueueError;
import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.application.port.CurrentActor;
import com.managementcustomerservice.shared.domain.Problem;
import com.managementcustomerservice.shared.domain.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class Customers {
    private final CustomerRepository customers;
    private final CurrentActor actor;
    private final Accounts accounts;
    private final Counters counters;

    public long create(CustomerDetails details) {
        actor.require(Role.CASHIER);
        return customers.insert(details, null);
    }

    public long register(CustomerRegistration registration) {
        var details = registration.details();
        long account = accounts.registerCustomer(registration.username(), details.email(), registration.password());
        long id = customers.insert(details, account);
        counters.issue(id, TicketType.SUBSCRIPTION);
        return id;
    }

    @Transactional(readOnly = true)
    public Page<CustomerView> search(Search query) {
        actor.require(Role.CASHIER);
        return customers.search(query);
    }

    @Transactional(readOnly = true)
    public CustomerView lookup(String identification) {
        actor.require(Role.CASHIER);
        return customers.findByIdentification(identification).orElseThrow(Problem::missing);
    }

    public void edit(long id, CustomerDetails details) {
        actor.require(Role.CASHIER);
        customers.lock(id);
        customers.update(id, details);
    }

    public void delete(long id) {
        actor.require(Role.CASHIER);
        var customer = customers.lock(id);
        Problem.require(!customers.hasCurrentContract(id), BillingError.ACTIVE_CONTRACT);
        Problem.require(!customers.hasOpenTickets(id), QueueError.OPEN_TICKETS);
        if (customer.accountId() != null) accounts.retireCustomer(customer.accountId());
        customers.retire(id);
    }

    public void changeStatus(long id, CustomerStatus status) {
        actor.require(Role.CASHIER);
        var customer = customers.lock(id);
        boolean active = status == CustomerStatus.ACTIVE;
        Problem.require(active || !customers.hasOpenTickets(id), QueueError.OPEN_TICKETS);
        if (customer.accountId() != null) accounts.changeCustomerAccess(customer.accountId(), active);
        customers.changeStatus(id, status);
    }
}
