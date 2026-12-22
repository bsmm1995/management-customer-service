package com.managementcustomerservice.billing.application.port.out;

import com.managementcustomerservice.billing.domain.model.PaymentMethod;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

public interface PaymentMethodRepositoryPort {
    /**
     * Keeps the method from being retired while a contract starts to reference it.
     */
    void requireAvailable(long id);

    void lock(long id);

    long save(PaymentMethod method);

    void retire(long id);

    PageResult<PaymentMethod> search(PageQuery query);
}
