package com.managementcustomerservice.billing.application.port.out;

import com.managementcustomerservice.billing.application.dto.view.PaymentView;
import com.managementcustomerservice.billing.domain.model.Payment;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

public interface PaymentRepositoryPort {
    long save(Payment payment);

    void retire(long id);

    PageResult<PaymentView> search(PageQuery query);
}
