package com.managementcustomerservice.customer.application.port.out;

import com.managementcustomerservice.customer.application.dto.view.CustomerView;
import com.managementcustomerservice.customer.domain.model.Customer;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.Optional;

public interface CustomerRepositoryPort {
    Optional<Customer> findForUpdate(long id);

    Optional<Long> findIdByAccount(long accountId);

    long save(Customer customer);

    void retire(long id);

    PageResult<CustomerView> search(PageQuery query);

    Optional<CustomerView> findByIdentification(String identification);
}
