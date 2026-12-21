package com.managementcustomerservice.queue.adapter;

import com.managementcustomerservice.queue.application.CounterPort;
import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.adapter.Database;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Problem;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class PostgresCounters implements CounterPort {
    private final Database db;

    PostgresCounters(Database db) { this.db = db; }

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
        Problem.require(added == 1, "CASH_REGISTER_CAPACITY_EXCEEDED");
    }

    @Override
    public void release(long register, long cashier) {
        lock(register);
        Problem.require(!db.exists("""
                select exists(select from registers r join sessions s on s.id=r.session_id
                where r.id=? and s.user_id=? and s.expires_at>now()) or exists(
                select from tickets where register_id=? and cashier_id=? and status='IN_PROGRESS')
                """, register, cashier, register, cashier), "CASH_REGISTER_ALREADY_IN_USE");
        db.change("delete from assignments where register_id=? and cashier_id=?", register, cashier);
    }

    @Override
    public void open(long register, long cashier, UUID session) {
        lock(register);
        db.one("select slot from assignments where register_id=? and cashier_id=?", register, cashier);
        int changed = db.update("""
                update registers r set session_id=? where id=? and not exists
                (select from sessions where id=r.session_id and expires_at>now()) and not exists
                (select from tickets where register_id=r.id and status='IN_PROGRESS' and cashier_id<>?)
                """, session, register, cashier);
        Problem.require(changed == 1, "CASH_REGISTER_ALREADY_IN_USE");
    }

    @Override
    public void close(long register, UUID session) {
        lock(register);
        Problem.require(!db.exists("select exists(select from tickets where register_id=? and status='IN_PROGRESS')",
                register), "SERVICE_IN_PROGRESS");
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

    @Override
    public Page<Map<String,Object>> registers(Search query) {
        return db.page(query, """
                select r.id,r.name,coalesce(s.expires_at>now(),false) occupied
                from registers r left join sessions s on s.id=r.session_id
                where r.deleted_at is null and r.name ilike ? escape '!'
                """, query.pattern());
    }

    @Override
    public Page<Map<String,Object>> tickets(Search query, long user, String role, String status) {
        return db.page(query, """
                select t.id,t.customer_id "customerId",t.code,t.type,t.status,
                t.register_id "registerId",t.cashier_id "cashierId" from tickets t
                join customers c on c.id=t.customer_id where t.deleted_at is null and c.deleted_at is null
                and t.status=coalesce(?,t.status) and t.code ilike ? escape '!' and (? in ('ADMIN','MANAGER')
                or (?='CASHIER' and t.cashier_id=?) or (?='CUSTOMER' and c.user_id=?))
                """, status, query.pattern(), role, role, user, role, user);
    }
}
