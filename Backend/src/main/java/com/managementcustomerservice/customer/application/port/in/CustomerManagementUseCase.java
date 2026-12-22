package com.managementcustomerservice.customer.application.port.in;

import com.managementcustomerservice.customer.application.dto.view.CustomerView;
import com.managementcustomerservice.customer.domain.model.CustomerDetails;
import com.managementcustomerservice.customer.domain.model.CustomerStatus;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

public interface CustomerManagementUseCase {
    long create(CustomerDetails details);

    void update(long id, CustomerDetails details);

    void changeStatus(long id, CustomerStatus status);

    void retire(long id);

    PageResult<CustomerView> search(PageQuery query);

    CustomerView findByIdentification(String identification);
}
