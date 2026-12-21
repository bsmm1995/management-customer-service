package com.managementcustomerservice.queue.application.port;

import com.managementcustomerservice.queue.application.RegisterView;
import com.managementcustomerservice.queue.application.TicketView;
import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Role;

import java.util.UUID;

public interface Counters {
    void assign(long register, long cashier);

    void release(long register, long cashier);

    void open(long register, long cashier, UUID session);

    void close(long register, UUID session);

    void route(long ticket, long register, long cashier, long manager);

    void start(long ticket, long cashier, UUID session);

    void complete(long ticket, TicketType type, long customer, long cashier, UUID session);

    void retire(long ticket);

    void vacate(long register);

    long customer(long user);

    long issue(long customer, TicketType type);

    Page<RegisterView> registers(Search query, long user, UUID session);

    Page<TicketView> tickets(Search query, long user, Role role, String status);
}
