package com.managementcustomerservice.customer.application.port;

import com.managementcustomerservice.customer.application.CustomerDetails;
import com.managementcustomerservice.customer.application.CustomerView;
import com.managementcustomerservice.customer.domain.CustomerStatus;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;

import java.util.Optional;

public interface CustomerRepository {
    /**
     * The account is null for customers created at the counter.
     */
    record LockedCustomer(long id, Long accountId) {
    }

    long insert(CustomerDetails details, Long accountId);

    Page<CustomerView> search(Search query);

    Optional<CustomerView> findByIdentification(String identification);

    LockedCustomer lock(long id);

    void update(long id, CustomerDetails details);

    void changeStatus(long id, CustomerStatus status);

    void retire(long id);

    boolean hasCurrentContract(long id);

    boolean hasOpenTickets(long id);
}
