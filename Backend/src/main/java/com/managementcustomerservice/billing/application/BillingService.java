package com.managementcustomerservice.billing.application;

import com.managementcustomerservice.billing.application.port.Ledger;
import com.managementcustomerservice.billing.domain.Agreement;
import com.managementcustomerservice.queue.application.port.Counters;
import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.application.port.CurrentActor;
import com.managementcustomerservice.shared.domain.BusinessDay;
import com.managementcustomerservice.shared.domain.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional
public class BillingService {
    private final Ledger ledger;
    private final Counters counters;
    private final CurrentActor actor;

    public long subscribe(long ticket, long customer, long plan, long method, LocalDate endDate) {
        actor.require(Role.CASHIER);
        var agreement = new Agreement(customer, plan, method, endDate);
        agreement.validateStart(BusinessDay.today());
        counters.complete(ticket, TicketType.SUBSCRIPTION, customer, actor.id(), actor.session());
        return ledger.create(agreement, null);
    }

    private Agreement attend(long id, long ticket, TicketType type) {
        actor.require(Role.CASHIER);
        var agreement = ledger.current(id);
        counters.complete(ticket, type, agreement.customer(), actor.id(), actor.session());
        return agreement;
    }

    public long changePlan(long id, long ticket, long plan) {
        var next = attend(id, ticket, TicketType.CHANGE_PLAN).replace(plan);
        ledger.replace(id);
        return ledger.create(next, id);
    }

    public void changeMethod(long id, long ticket, long method) {
        attend(id, ticket, TicketType.CHANGE_METHOD);
        ledger.changeMethod(id, method);
    }

    public void cancel(long id, long ticket) {
        attend(id, ticket, TicketType.CANCELLATION);
        ledger.cancel(id);
    }

    public long pay(long id, long ticket, BigDecimal amount) {
        attend(id, ticket, TicketType.PAYMENT);
        return ledger.record(id, ticket, amount);
    }

    public void archive(long id) {
        actor.require(Role.ADMIN);
        ledger.archive(id);
    }

    public void voidPayment(long id) {
        actor.require(Role.ADMIN);
        ledger.voidPayment(id);
    }

    @Transactional(readOnly = true)
    public Page<ContractView> contracts(Search query, Long customer) {
        actor.require(Role.CASHIER, Role.ADMIN);
        return ledger.contracts(query, customer);
    }

    @Transactional(readOnly = true)
    public Page<PaymentView> payments(Search query) {
        actor.require(Role.CASHIER, Role.ADMIN);
        return ledger.payments(query);
    }
}
