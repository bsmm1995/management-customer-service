package com.managementcustomerservice.billing.application.port.in;

import com.managementcustomerservice.billing.application.dto.view.ContractView;
import com.managementcustomerservice.billing.domain.model.ContractTerms;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

import java.util.UUID;

/**
 * Cashier operations complete the ticket being served, which must match the operation. Archiving needs no ticket.
 */
public interface ContractUseCase {
    UUID sign(UUID ticketId, ContractTerms terms);

    /**
     * Returns the identifier of the renewed contract.
     */
    UUID changePlan(UUID id, UUID ticketId, UUID serviceId);

    void changePaymentMethod(UUID id, UUID ticketId, UUID methodId);

    void cancel(UUID id, UUID ticketId);

    void archive(UUID id);

    /**
     * A null customer includes every contract.
     */
    PageResult<ContractView> list(PageQuery query, UUID customerId);
}
