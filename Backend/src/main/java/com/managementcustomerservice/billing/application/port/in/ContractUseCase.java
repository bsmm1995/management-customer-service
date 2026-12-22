package com.managementcustomerservice.billing.application.port.in;

import com.managementcustomerservice.billing.application.dto.view.ContractView;
import com.managementcustomerservice.billing.domain.model.ContractTerms;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

/**
 * Every change consumes a ticket of the matching type that the cashier is serving.
 */
public interface ContractUseCase {
    long sign(long ticketId, ContractTerms terms);

    /**
     * Returns the identifier of the renewed contract.
     */
    long changePlan(long id, long ticketId, long serviceId);

    void changePaymentMethod(long id, long ticketId, long methodId);

    void cancel(long id, long ticketId);

    void archive(long id);

    /**
     * A null customer includes every contract.
     */
    PageResult<ContractView> list(PageQuery query, Long customerId);
}
