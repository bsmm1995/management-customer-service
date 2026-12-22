package com.managementcustomerservice.billing.domain.model;

import com.managementcustomerservice.billing.domain.exception.BillingError;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
public class Contract {
    private final UUID id;
    private final UUID customerId;
    private final UUID serviceId;
    private final UUID previousId;
    /**
     * Price agreed when signing. Editing the plan later does not change it.
     */
    private final Money monthlyPrice;
    private final LocalDate startDate;
    private UUID methodId;
    private LocalDate endDate;
    private ContractStatus status;

    public static Contract sign(ContractTerms terms, Money price, LocalDate today) {
        BusinessException.require(terms.endDate().isAfter(today), BillingError.INVALID_END_DATE);
        return builder()
            .customerId(terms.customerId()).serviceId(terms.serviceId()).methodId(terms.methodId())
            .monthlyPrice(price).startDate(today).endDate(terms.endDate())
            .status(ContractStatus.ACTIVE).build();
    }

    /**
     * Closes this contract and returns its renewal, which keeps the original end date.
     */
    public Contract renewWith(UUID newServiceId, Money price, LocalDate today) {
        requireCurrent(today);
        BusinessException.require(!newServiceId.equals(serviceId), BillingError.SAME_SERVICE);
        status = ContractStatus.REPLACED;
        return builder()
            .previousId(id).customerId(customerId).serviceId(newServiceId).methodId(methodId)
            .monthlyPrice(price).startDate(today).endDate(endDate)
            .status(ContractStatus.RENEWED).build();
    }

    public void changePaymentMethod(UUID newMethodId, LocalDate today) {
        requireCurrent(today);
        BusinessException.require(!newMethodId.equals(methodId), BillingError.SAME_PAYMENT_METHOD);
        methodId = newMethodId;
    }

    public void cancel(LocalDate today) {
        requireCurrent(today);
        status = ContractStatus.CANCELLED;
        endDate = today;
    }

    public void ensureCanArchive(LocalDate today) {
        BusinessException.require(!isCurrent(today), CommonError.ACTIVE_CONTRACT);
    }

    public void requireCurrent(LocalDate today) {
        BusinessException.require(isCurrent(today), BillingError.CONTRACT_NOT_CURRENT);
    }

    public void requirePayable(Money amount, LocalDate today) {
        requireCurrent(today);
        BusinessException.require(amount.isMultipleOf(monthlyPrice), BillingError.AMOUNT_MISMATCH);
    }

    private boolean isCurrent(LocalDate today) {
        return status.isCurrent() && !endDate.isBefore(today);
    }
}
