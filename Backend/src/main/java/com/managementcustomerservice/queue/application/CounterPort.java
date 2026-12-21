package com.managementcustomerservice.queue.application;

import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import java.util.Map;
import java.util.UUID;

public interface CounterPort {
    void assign(long register, long cashier);
    void release(long register, long cashier);
    void open(long register, long cashier, UUID session);
    void close(long register, UUID session);
    void route(long ticket, long register, long cashier, long manager);
    void start(long ticket, long cashier, UUID session);
    void retire(long ticket);
    long customer(long user);
    long issue(long customer, TicketType type);
    Page<Map<String,Object>> registers(Search query);
    Page<Map<String,Object>> tickets(Search query, long user, String role, String status);
}
