package com.managementcustomerservice.billing.adapter;

import com.managementcustomerservice.billing.application.Ledger;
import com.managementcustomerservice.billing.domain.Agreement;
import com.managementcustomerservice.shared.adapter.Database;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Problem;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class PostgresLedger implements Ledger {
    private final Database db;

    PostgresLedger(Database db) { this.db = db; }

    @Override
    public Page<Map<String,Object>> list(View view, Search query) {
        return switch (view) {
            case SERVICES -> db.page(query, """
                    select id,name,description,equipment,speed_mbps "speedMbps",price
                    from services where deleted_at is null and name ilike ? escape '!'
                    """, query.pattern());
            case METHODS -> db.page(query, "select id,name from methods where deleted_at is null and name ilike ? escape '!'",
                    query.pattern());
            case CONTRACTS -> db.page(query, """
                    select id,customer_id "customerId",service_id "serviceId",method_id "methodId",
                    end_date::text "endDate",status from contracts
                    where deleted_at is null and (? or id=?)
                    """, query.text().isEmpty(), identifier(query.text()));
            case PAYMENTS -> db.page(query, """
                    select id,contract_id "contractId",amount from payments
                    where deleted_at is null and (? or contract_id=?)
                    """, query.text().isEmpty(), identifier(query.text()));
        };
    }

    private static long identifier(String text) {
        if (text.isEmpty()) return 0;
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException invalid) {
            return 0;
        }
    }

    @Override
    public void complete(long ticket, String type, long customer, long cashier, UUID session) {
        db.one("select id from registers where session_id=? for update", session);
        int count = db.update("""
                update tickets set status='COMPLETED',completed_at=now()
                where id=? and type=? and customer_id=? and cashier_id=? and status='IN_PROGRESS'
                and register_id=(select id from registers where session_id=?) and deleted_at is null
                """, ticket, type, customer, cashier, session);
        Problem.require(count == 1, "TICKET_MISMATCH");
    }

    @Override
    public Agreement current(long id) {
        var row = db.one("""
                select customer_id,service_id,method_id,end_date from contracts
                where id=? and status in ('ACTIVE','RENEWED') and deleted_at is null
                and end_date>=(now() at time zone 'America/Guayaquil')::date for update
                """, id);
        return new Agreement((Long) row.get("customer_id"), (Long) row.get("service_id"),
                (Long) row.get("method_id"), ((Date) row.get("end_date")).toLocalDate());
    }

    @Override
    public long create(Agreement agreement, Long previous) {
        db.one("select id from customers where id=? and deleted_at is null for update", agreement.customer());
        return db.number("""
                insert into contracts(customer_id,service_id,method_id,end_date,previous_id,status)
                values(?,?,?,?,?,?) returning id
                """, agreement.customer(), agreement.plan(), agreement.method(), agreement.endDate(), previous,
                previous == null ? "ACTIVE" : "RENEWED");
    }

    @Override
    public void replace(long id) {
        db.change("update contracts set status='REPLACED' where id=?", id);
    }

    @Override
    public void method(long id, long method) {
        db.change("update contracts set method_id=? where id=?", method, id);
    }

    @Override
    public void cancel(long id) {
        db.change("""
                update contracts set status='CANCELLED',end_date=(now() at time zone 'America/Guayaquil')::date where id=?
                """, id);
    }

    @Override
    public void archive(long id) {
        db.change("""
                update contracts set deleted_at=now() where id=? and status in ('CANCELLED','REPLACED')
                and deleted_at is null
                """, id);
    }

    @Override
    public long record(long id, long ticket, BigDecimal amount) {
        return db.number("insert into payments(contract_id,ticket_id,amount) values(?,?,?) returning id",
                id, ticket, amount);
    }
}
