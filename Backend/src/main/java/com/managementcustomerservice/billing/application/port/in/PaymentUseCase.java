package com.managementcustomerservice.billing.application.port.in;

import com.managementcustomerservice.billing.application.dto.view.PaymentView;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.math.BigDecimal;

public interface PaymentUseCase {
    long pay(long contractId, long ticketId, BigDecimal amount);

    void voidPayment(long id);

    PageResult<PaymentView> list(PageQuery query);
}
