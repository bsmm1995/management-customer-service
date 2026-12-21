package com.managementcustomerservice.billing.application.port;

import com.managementcustomerservice.billing.application.ContractView;
import com.managementcustomerservice.billing.application.PaymentView;
import com.managementcustomerservice.billing.domain.Agreement;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;

import java.math.BigDecimal;

public interface Ledger {
    /**
     * The customer is null when contracts of every customer are requested.
     */
    Page<ContractView> contracts(Search search, Long customer);

    Page<PaymentView> payments(Search search);

    Agreement current(long id);

    long create(Agreement agreement, Long previous);

    void replace(long id);

    void changeMethod(long id, long method);

    void cancel(long id);

    void archive(long id);

    long record(long id, long ticket, BigDecimal amount);

    void voidPayment(long id);
}
