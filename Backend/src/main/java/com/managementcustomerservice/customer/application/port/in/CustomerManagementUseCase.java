package com.managementcustomerservice.customer.application.port.in;

import com.managementcustomerservice.customer.application.dto.view.CustomerView;
import com.managementcustomerservice.customer.domain.model.CustomerDetails;
import com.managementcustomerservice.customer.domain.model.CustomerStatus;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.UUID;

public interface CustomerManagementUseCase {
    UUID create(CustomerDetails details);

    void update(UUID id, CustomerDetails details);

    void changeStatus(UUID id, CustomerStatus status);

    void retire(UUID id);

    PageResult<CustomerView> search(PageQuery query);

    CustomerView findByIdentification(String identification);
}
