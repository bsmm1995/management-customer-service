package com.managementcustomerservice.billing.adapter.outbound.persistence;

import com.managementcustomerservice.billing.application.ContractView;
import com.managementcustomerservice.billing.application.PaymentView;
import com.managementcustomerservice.billing.application.port.Ledger;
import com.managementcustomerservice.billing.domain.Agreement;
import com.managementcustomerservice.billing.domain.BillingError;
import com.managementcustomerservice.billing.domain.ContractStatus;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Database;
import com.managementcustomerservice.shared.adapter.outbound.persistence.EntityStore;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Filter;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.BusinessDay;
import com.managementcustomerservice.shared.domain.Problem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
@RequiredArgsConstructor
class JpaLedger implements Ledger {
    private final EntityStore store;
    private final Database db;
    private final BillingEntityMapper mapper;

    @Override
    public Page<ContractView> contracts(Search search, Long customer) {
        var filter = identified(search, "e.id = :id");
        if (customer != null) filter = filter.and("e.customerId = :customer", "customer", customer);
        return store.page(ContractEntity.class, "join fetch e.service join fetch e.method", filter, search, mapper::toView);
    }

    @Override
    public Page<PaymentView> payments(Search search) {
        return store.page(PaymentEntity.class, identified(search, "e.contract.id = :id"), search, mapper::toView);
    }

    private static Filter identified(Search search, String condition) {
        if (search.text().isEmpty()) return Filter.active();
        return Filter.active().and(condition, "id", identifier(search.text()));
    }

    /**
     * Generated identifiers start at one, so zero matches nothing.
     */
    private static long identifier(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException _) {
            return 0;
        }
    }

    @Override
    public Agreement current(long id) {
        var contract = locked(id);
        if (!contract.getStatus().isCurrent() || contract.getEndDate().isBefore(BusinessDay.today()))
            throw Problem.missing();
        return new Agreement(contract.getCustomerId(), contract.getService().getId(), contract.getMethod().getId(),
            contract.getEndDate());
    }

    @Override
    public long create(Agreement agreement, Long previous) {
        db.one("select id from customers where id=? and deleted_at is null for update", agreement.customer());
        var contract = new ContractEntity();
        contract.setCustomerId(agreement.customer());
        contract.setService(store.shared(ServiceEntity.class, agreement.plan()));
        contract.setMethod(store.shared(MethodEntity.class, agreement.method()));
        contract.setStartDate(BusinessDay.today());
        contract.setEndDate(agreement.endDate());
        contract.setPreviousId(previous);
        contract.setStatus(previous == null ? ContractStatus.ACTIVE : ContractStatus.RENEWED);
        return store.insert(contract);
    }

    @Override
    public void replace(long id) {
        locked(id).setStatus(ContractStatus.REPLACED);
        store.save();
    }

    @Override
    public void changeMethod(long id, long method) {
        locked(id).setMethod(store.shared(MethodEntity.class, method));
        store.save();
    }

    @Override
    public void cancel(long id) {
        var contract = locked(id);
        contract.setStatus(ContractStatus.CANCELLED);
        contract.setEndDate(BusinessDay.today());
        store.save();
    }

    @Override
    public void archive(long id) {
        var contract = locked(id);
        Problem.require(!contract.getStatus().isCurrent(), BillingError.ACTIVE_CONTRACT);
        store.retire(contract);
    }

    @Override
    public long record(long id, long ticket, BigDecimal amount) {
        var payment = new PaymentEntity();
        payment.setContract(store.reference(ContractEntity.class, id));
        payment.setTicketId(ticket);
        payment.setAmount(amount);
        return store.insert(payment);
    }

    @Override
    public void voidPayment(long id) {
        store.retire(store.locked(PaymentEntity.class, id));
    }

    private ContractEntity locked(long id) {
        return store.locked(ContractEntity.class, id);
    }
}
