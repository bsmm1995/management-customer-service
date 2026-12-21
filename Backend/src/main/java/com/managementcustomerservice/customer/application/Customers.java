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
    private final CustomerRepository customerRepository;
    private final CurrentActor actor;
    private final Accounts accounts;
    private final Counters counters;

    public long create(CustomerDetails details) {
        actor.require(Role.CASHIER);
        return customerRepository.insert(details, null);
    }

    public long register(CustomerRegistration registration) {
        var details = registration.details();
        long account = accounts.registerCustomer(registration.username(), details.email(), registration.password());
        long id = customerRepository.insert(details, account);
        counters.issue(id, TicketType.SUBSCRIPTION);
        return id;
    }

    @Transactional(readOnly = true)
    public Page<CustomerView> search(Search query) {
        actor.require(Role.CASHIER);
        return customerRepository.search(query);
    }

    @Transactional(readOnly = true)
    public CustomerView lookup(String identification) {
        actor.require(Role.CASHIER);
        return customerRepository.findByIdentification(identification).orElseThrow(Problem::missing);
    }

    public void edit(long id, CustomerDetails details) {
        actor.require(Role.CASHIER);
        customerRepository.lock(id);
        customerRepository.update(id, details);
    }

    public void delete(long id) {
        actor.require(Role.CASHIER);
        var customer = customerRepository.lock(id);
        Problem.require(!customerRepository.hasCurrentContract(id), BillingError.ACTIVE_CONTRACT);
        Problem.require(!customerRepository.hasOpenTickets(id), QueueError.OPEN_TICKETS);
        if (customer.accountId() != null) accounts.retireCustomer(customer.accountId());
        customerRepository.retire(id);
    }

    public void changeStatus(long id, CustomerStatus status) {
        actor.require(Role.CASHIER);
        var customer = customerRepository.lock(id);
        boolean active = status == CustomerStatus.ACTIVE;
        Problem.require(active || !customerRepository.hasOpenTickets(id), QueueError.OPEN_TICKETS);
        if (customer.accountId() != null) accounts.changeCustomerAccess(customer.accountId(), active);
        customerRepository.changeStatus(id, status);
    }
}
