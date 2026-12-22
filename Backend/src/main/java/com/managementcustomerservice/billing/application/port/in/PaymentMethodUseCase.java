package com.managementcustomerservice.billing.application.port.in;

import com.managementcustomerservice.billing.domain.model.PaymentMethod;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.UUID;

public interface PaymentMethodUseCase {
    UUID create(String name);

    void rename(UUID id, String name);

    void retire(UUID id);

    PageResult<PaymentMethod> list(PageQuery query);
}
