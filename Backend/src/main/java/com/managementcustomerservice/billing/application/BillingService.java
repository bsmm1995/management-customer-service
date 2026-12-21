package com.managementcustomerservice.billing.application;

import com.managementcustomerservice.billing.domain.Agreement;
import com.managementcustomerservice.shared.adapter.Actor;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BillingService {
    private static final String CASHIER = "CASHIER";
    private final Ledger ledger;
    private final Actor actor;

    public BillingService(Ledger ledger, Actor actor) {
        this.ledger = ledger;
        this.actor = actor;
    }

    public long subscribe(long ticket, long customer, long plan, long method, LocalDate endDate) {
        actor.require(CASHIER);
        var agreement = new Agreement(customer, plan, method, endDate);
        agreement.validateStart(LocalDate.now(ZoneId.of("America/Guayaquil")));
        ledger.complete(ticket, "SUBSCRIPTION", customer, actor.id(), actor.session());
        return ledger.create(agreement, null);
    }

    private Agreement attend(long id, long ticket, String type) {
        actor.require(CASHIER);
        var agreement = ledger.current(id);
        ledger.complete(ticket, type, agreement.customer(), actor.id(), actor.session());
        return agreement;
    }

    public long changePlan(long id, long ticket, long plan) {
        var next = attend(id, ticket, "CHANGE_PLAN").replace(plan);
        ledger.replace(id);
        return ledger.create(next, id);
    }

    public void changeMethod(long id, long ticket, long method) {
        attend(id, ticket, "CHANGE_METHOD");
        ledger.method(id, method);
    }

    public void cancel(long id, long ticket) {
        attend(id, ticket, "CANCELLATION");
        ledger.cancel(id);
    }

    public long pay(long id, long ticket, BigDecimal amount) {
        attend(id, ticket, "PAYMENT");
        return ledger.record(id, ticket, amount);
    }

    public void archive(long id) {
        actor.require("ADMIN");
        ledger.archive(id);
    }

    @Transactional(readOnly = true)
    public Page<Map<String,Object>> services(Search query) { return ledger.list(Ledger.View.SERVICES, query); }

    @Transactional(readOnly = true)
    public Page<Map<String,Object>> methods(Search query) { return ledger.list(Ledger.View.METHODS, query); }

    @Transactional(readOnly = true)
    public Page<Map<String,Object>> contracts(Search query) {
        actor.require(CASHIER, "ADMIN");
        return ledger.list(Ledger.View.CONTRACTS, query);
    }

    @Transactional(readOnly = true)
    public Page<Map<String,Object>> payments(Search query) {
        actor.require(CASHIER);
        return ledger.list(Ledger.View.PAYMENTS, query);
    }
}
