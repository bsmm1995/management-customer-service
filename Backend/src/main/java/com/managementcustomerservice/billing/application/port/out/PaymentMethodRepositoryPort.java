package com.managementcustomerservice.billing.application.port.out;

import com.managementcustomerservice.billing.domain.model.PaymentMethod;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.UUID;

public interface PaymentMethodRepositoryPort {
    /**
     * Keeps the method from being retired while a contract starts to reference it.
     */
    void requireAvailable(UUID id);

    void lock(UUID id);

    UUID save(PaymentMethod method);

    void retire(UUID id);

    PageResult<PaymentMethod> search(PageQuery query);
}
