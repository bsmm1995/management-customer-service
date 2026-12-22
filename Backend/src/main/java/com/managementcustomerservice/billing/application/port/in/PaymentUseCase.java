package com.managementcustomerservice.billing.application.port.in;

import com.managementcustomerservice.billing.application.dto.view.PaymentView;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentUseCase {
    UUID pay(UUID contractId, UUID ticketId, BigDecimal amount);

    void voidPayment(UUID id);

    PageResult<PaymentView> list(PageQuery query);
}
