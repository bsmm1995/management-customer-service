package com.managementcustomerservice.customer.application.port.out;

import com.managementcustomerservice.customer.application.dto.view.CustomerView;
import com.managementcustomerservice.customer.domain.model.Customer;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepositoryPort {
    Optional<Customer> findForUpdate(UUID id);

    Optional<UUID> findIdByAccount(UUID accountId);

    UUID save(Customer customer);

    void retire(UUID id);

    PageResult<CustomerView> search(PageQuery query);

    Optional<CustomerView> findByIdentification(String identification);
}
