package com.managementcustomerservice.billing.domain.model;

import com.managementcustomerservice.billing.domain.exception.BillingError;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class Contract {
    private final Long id;
    private final long customerId;
    private final long serviceId;
    private long methodId;
    private final Long previousId;
    private final LocalDate startDate;
    private LocalDate endDate;
    private ContractStatus status;

    public static Contract sign(ContractTerms terms, LocalDate today) {
        BusinessException.require(terms.endDate().isAfter(today), BillingError.INVALID_END_DATE);
        return builder().customerId(terms.customerId()).serviceId(terms.serviceId()).methodId(terms.methodId())
            .startDate(today).endDate(terms.endDate()).status(ContractStatus.ACTIVE).build();
    }

    /**
     * Closes this contract and returns its renewal, which keeps the original end date.
     */
    public Contract renewWith(long newServiceId, LocalDate today) {
        requireCurrent(today);
        BusinessException.require(newServiceId != serviceId, BillingError.SAME_SERVICE);
        status = ContractStatus.REPLACED;
        return builder().customerId(customerId).serviceId(newServiceId).methodId(methodId).previousId(id)
            .startDate(today).endDate(endDate).status(ContractStatus.RENEWED).build();
    }

    public void changePaymentMethod(long newMethodId, LocalDate today) {
        requireCurrent(today);
        BusinessException.require(newMethodId != methodId, BillingError.SAME_PAYMENT_METHOD);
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

    private boolean isCurrent(LocalDate today) {
        return status.isCurrent() && !endDate.isBefore(today);
    }
}
