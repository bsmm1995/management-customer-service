package com.managementcustomerservice.billing.application.port.in;

import com.managementcustomerservice.billing.domain.model.PaymentMethod;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

public interface PaymentMethodUseCase {
    long create(String name);

    void rename(long id, String name);

    void retire(long id);

    PageResult<PaymentMethod> list(PageQuery query);
}
