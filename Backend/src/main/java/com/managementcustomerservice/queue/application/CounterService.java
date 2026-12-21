package com.managementcustomerservice.queue.application;

import com.managementcustomerservice.queue.application.port.ActivityReport;
import com.managementcustomerservice.queue.application.port.Counters;
import com.managementcustomerservice.queue.application.port.RegisterRepository;
import com.managementcustomerservice.queue.domain.ActivityGroup;
import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.application.DateRange;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.application.port.CurrentActor;
import com.managementcustomerservice.shared.domain.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CounterService {
    private final Counters counters;
    private final RegisterRepository registers;
    private final ActivityReport activity;
    private final CurrentActor actor;

    public long createRegister(String name) {
        actor.require(Role.ADMIN);
        return registers.insert(name);
    }

    public void editRegister(long id, String name) {
        actor.require(Role.ADMIN);
        registers.rename(id, name);
    }

    public void deleteRegister(long id) {
        actor.require(Role.ADMIN);
        counters.vacate(id);
        registers.retire(id);
    }

    public void assign(long id, long cashierId) {
        actor.require(Role.MANAGER);
        counters.assign(id, cashierId);
    }

    public void unassign(long id, long cashierId) {
        actor.require(Role.MANAGER);
        counters.release(id, cashierId);
    }

    public void openRegister(long id) {
        actor.require(Role.CASHIER);
        counters.open(id, actor.id(), actor.session());
    }

    public void closeRegister(long id) {
        actor.require(Role.CASHIER);
        counters.close(id, actor.session());
    }

    public void routeTicket(long id, long registerId, long cashierId) {
        actor.require(Role.MANAGER);
        counters.route(id, registerId, cashierId, actor.id());
    }

    public void startTicket(long id) {
        actor.require(Role.CASHIER);
        counters.start(id, actor.id(), actor.session());
    }

    public void deleteTicket(long id) {
        actor.require(Role.MANAGER);
        counters.retire(id);
    }

    public long createTicket(long customerId, TicketType type) {
        actor.require(Role.CASHIER);
        return counters.issue(customerId, type);
    }

    public long requestTicket(TicketType type) {
        actor.require(Role.CUSTOMER);
        return counters.issue(counters.customer(actor.id()), type);
    }

    @Transactional(readOnly = true)
    public Page<RegisterView> registers(Search query) {
        actor.require(Role.ADMIN, Role.MANAGER, Role.CASHIER);
        return counters.registers(query, actor.id(), actor.session());
    }

    @Transactional(readOnly = true)
    public Page<TicketView> tickets(Search query, String status) {
        return counters.tickets(query, actor.id(), actor.role(), status);
    }

    @Transactional(readOnly = true)
    public Page<ActivityView> activity(ActivityGroup group, DateRange range, Search query) {
        actor.require(Role.ADMIN);
        return activity.completedTickets(group, range, query);
    }
}
