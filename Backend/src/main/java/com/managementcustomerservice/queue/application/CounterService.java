package com.managementcustomerservice.queue.application;

import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.adapter.Actor;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CounterService {
    private static final String MANAGER = "MANAGER";
    private static final String CASHIER = "CASHIER";
    private final CounterPort counters;
    private final Actor actor;

    public CounterService(CounterPort counters, Actor actor) {
        this.counters = counters;
        this.actor = actor;
    }

    public void assign(long id, long cashierId) {
        actor.require(MANAGER);
        counters.assign(id, cashierId);
    }

    public void unassign(long id, long cashierId) {
        actor.require(MANAGER);
        counters.release(id, cashierId);
    }

    public void openRegister(long id) {
        actor.require(CASHIER);
        counters.open(id, actor.id(), actor.session());
    }

    public void closeRegister(long id) {
        actor.require(CASHIER);
        counters.close(id, actor.session());
    }

    public void routeTicket(long id, long registerId, long cashierId) {
        actor.require(MANAGER);
        counters.route(id, registerId, cashierId, actor.id());
    }

    public void startTicket(long id) {
        actor.require(CASHIER);
        counters.start(id, actor.id(), actor.session());
    }

    public void deleteTicket(long id) {
        actor.require(MANAGER);
        counters.retire(id);
    }

    public long createTicket(long customerId, String type) {
        actor.require(CASHIER);
        return counters.issue(customerId, TicketType.valueOf(type));
    }

    public long requestTicket(String type) {
        actor.require("CUSTOMER");
        return counters.issue(counters.customer(actor.id()), TicketType.valueOf(type));
    }

    @Transactional(readOnly = true)
    public Page<Map<String,Object>> registers(Search query) {
        actor.require("ADMIN", MANAGER, CASHIER);
        return counters.registers(query);
    }

    @Transactional(readOnly = true)
    public Page<Map<String,Object>> tickets(Search query, String status) {
        return counters.tickets(query, actor.id(), actor.role(), status);
    }
}
