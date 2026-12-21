package com.managementcustomerservice.queue.adapter.outbound.persistence;

import com.managementcustomerservice.queue.application.RegisterView;
import com.managementcustomerservice.queue.application.TicketView;
import com.managementcustomerservice.queue.application.port.Counters;
import com.managementcustomerservice.queue.domain.QueueError;
import com.managementcustomerservice.queue.domain.RegisterSession;
import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Database;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Problem;
import com.managementcustomerservice.shared.domain.Role;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
class PostgresCounters implements Counters {
    private final Database db;

    private void lock(long register) {
        db.one("select id from registers where id=? and deleted_at is null for update", register);
    }

    @Override
    public void assign(long register, long cashier) {
        db.one("select id from staff where id=? and role='CASHIER' and status='ACTIVE' and deleted_at is null for no key update", cashier);
        lock(register);
        int added = db.update("""
                insert into assignments(register_id,slot,cashier_id)
                select ?,s,? from generate_series(1,2) s where not exists
                (select from assignments where register_id=? and slot=s) order by s limit 1
                """, register, cashier, register);
        Problem.require(added == 1, QueueError.CASH_REGISTER_CAPACITY_EXCEEDED);
    }

    @Override
    public void release(long register, long cashier) {
        lock(register);
        Problem.require(!db.exists("""
                select exists(select from registers r join sessions s on s.id=r.session_id
                where r.id=? and s.user_id=? and s.expires_at>now()) or exists(
                select from tickets where register_id=? and cashier_id=? and status='IN_PROGRESS')
                """, register, cashier, register, cashier), QueueError.CASH_REGISTER_ALREADY_IN_USE);
        db.change("delete from assignments where register_id=? and cashier_id=?", register, cashier);
    }

    @Override
    public void open(long register, long cashier, UUID session) {
        lock(register);
        db.one("select slot from assignments where register_id=? and cashier_id=?", register, cashier);
        int changed = db.update("""
                update registers r set session_id=? where id=? and not exists
                (select from sessions where id=r.session_id and expires_at>now() and user_id<>?) and not exists
                (select from tickets where register_id=r.id and status='IN_PROGRESS' and cashier_id<>?)
                """, session, register, cashier, cashier);
        Problem.require(changed == 1, QueueError.CASH_REGISTER_ALREADY_IN_USE);
    }

    @Override
    public void close(long register, UUID session) {
        lock(register);
        Problem.require(!db.exists("select exists(select from tickets where register_id=? and status='IN_PROGRESS')",
                register), QueueError.SERVICE_IN_PROGRESS);
        db.change("update registers set session_id=null where id=? and session_id=?", register, session);
    }

    @Override
    public void route(long ticket, long register, long cashier, long manager) {
        db.one("select id from staff where id=? and status='ACTIVE' and deleted_at is null for no key update", cashier);
        lock(register);
        db.one("select slot from assignments where register_id=? and cashier_id=?", register, cashier);
        db.change("""
                update tickets set register_id=?,cashier_id=?,manager_id=?
                where id=? and status='WAITING' and deleted_at is null
                """, register, cashier, manager, ticket);
    }

    @Override
    public void start(long ticket, long cashier, UUID session) {
        db.one("select id from registers where session_id=? for update", session);
        db.change("""
                update tickets set status='IN_PROGRESS' where id=? and cashier_id=? and status='WAITING'
                and deleted_at is null and register_id=(select id from registers where session_id=?)
                """, ticket, cashier, session);
    }

    @Override
    public void complete(long ticket, TicketType type, long customer, long cashier, UUID session) {
        db.one("select id from registers where session_id=? for update", session);
        int count = db.update("""
                update tickets set status='COMPLETED',completed_at=now()
                where id=? and type=? and customer_id=? and cashier_id=? and status='IN_PROGRESS'
                and register_id=(select id from registers where session_id=?) and deleted_at is null
                """, ticket, type.name(), customer, cashier, session);
        Problem.require(count == 1, QueueError.TICKET_MISMATCH);
    }

    @Override
    public void vacate(long register) {
        lock(register);
        Problem.require(!db.exists("""
                select exists(select from registers r join sessions s on s.id=r.session_id
                where r.id=? and s.expires_at>now())
                """, register), QueueError.CASH_REGISTER_ALREADY_IN_USE);
        Problem.require(!db.exists("""
                select exists(select from tickets where register_id=? and deleted_at is null
                and status in ('WAITING','IN_PROGRESS'))
                """, register), QueueError.OPEN_TICKETS);
        db.update("delete from assignments where register_id=?", register);
    }

    @Override
    public void retire(long ticket) {
        db.change("update tickets set deleted_at=now() where id=? and deleted_at is null and status='WAITING'", ticket);
    }

    @Override
    public long customer(long user) {
        return db.number("select coalesce((select id from customers where user_id=? and deleted_at is null),0)", user);
    }

    @Override
    public long issue(long customer, TicketType type) {
        db.one("select id from customers where id=? and deleted_at is null and status='ACTIVE' for update", customer);
        boolean active = db.exists("""
                select exists(select from contracts where customer_id=? and status in ('ACTIVE','RENEWED')
                and deleted_at is null and end_date>=(now() at time zone 'America/Guayaquil')::date)
                """, customer);
        return db.number("""
                insert into tickets(business_day,code,customer_id,type)
                select d,next_ticket(?,d),?,? from (select (now() at time zone 'America/Guayaquil')::date d) dates
                returning id
                """, type.prefix(active), customer, type.name());
    }

    private record RegisterRow(long id, String name, RegisterSession session) {
    }

    private record AssignmentRow(long registerId, long id, String username) {
    }

    @Override
    public Page<RegisterView> registers(Search query, long user, UUID session) {
        var page = db.page(RegisterRow.class, query, "name", """
                select r.id,r.name,case when s.id is null then 'AVAILABLE' when s.id=? then 'CURRENT'
                when s.user_id=? then 'PREVIOUS' else 'OCCUPIED' end "session"
                from registers r left join sessions s on s.id=r.session_id and s.expires_at>now()
                where r.deleted_at is null and r.name ilike ? escape '!'
                """, session, user, query.pattern());
        Object identifiers = page.rows().stream().map(RegisterRow::id).toArray(Long[]::new);
        var cashiers = db.list(AssignmentRow.class, """
                select a.register_id,s.id,s.username from assignments a join staff s on s.id=a.cashier_id
                where a.register_id=any(?) order by a.slot
                """, identifiers).stream().collect(Collectors.groupingBy(AssignmentRow::registerId,
                Collectors.mapping(row -> new RegisterView.AssignedCashier(row.id(), row.username()), Collectors.toList())));
        var rows = page.rows().stream().map(row -> new RegisterView(row.id(), row.name(), row.session(),
                cashiers.getOrDefault(row.id(), List.of()))).toList();
        return new Page<>(rows, page.page(), page.size(), page.total());
    }

    @Override
    public Page<TicketView> tickets(Search query, long user, Role role, String status) {
        return db.page(TicketView.class, query, "id desc", """
                select t.id,t.customer_id,c.first_name || ' ' || c.last_name customer_name,t.code,t.type,t.status,
                t.register_id,r.name register_name,t.cashier_id,s.username cashier_name from tickets t
                join customers c on c.id=t.customer_id left join registers r on r.id=t.register_id
                left join staff s on s.id=t.cashier_id where t.deleted_at is null and c.deleted_at is null
                and t.status=coalesce(?,t.status) and t.code ilike ? escape '!' and (? in ('ADMIN','MANAGER')
                or (?='CASHIER' and t.cashier_id=?) or (?='CUSTOMER' and c.user_id=?))
                """, status, query.pattern(), role.name(), role.name(), user, role.name(), user);
    }
}
