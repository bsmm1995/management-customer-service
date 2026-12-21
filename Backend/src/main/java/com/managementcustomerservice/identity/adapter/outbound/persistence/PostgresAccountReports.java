package com.managementcustomerservice.identity.adapter.outbound.persistence;

import com.managementcustomerservice.identity.application.MenuItem;
import com.managementcustomerservice.identity.application.port.AccountReports;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Database;
import com.managementcustomerservice.shared.application.DateRange;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
@RequiredArgsConstructor
class PostgresAccountReports implements AccountReports {
    private final Database db;

    @Override
    public Page<MenuItem> menu(Search query, Role role) {
        return db.page(MenuItem.class, query, "position", "select path,position from menu where role=?", role.name());
    }

    @Override
    public Map<String, Object> profile(long id) {
        return db.one("""
            select id,username,email,role,
            totals.waiting,totals."inProgress",totals.completed,
            (select count(*) from tickets t where completed_at>=date_trunc('day',now(),'America/Guayaquil')
                and (u.role='ADMIN' or t.manager_id=u.id or t.cashier_id=u.id)) attended,
            (select count(*) from staff where status='PENDING' and deleted_at is null
                and (u.role='ADMIN' or created_by=u.id)) pending
            from staff u cross join lateral (
                select count(*) filter(where status='WAITING') waiting,
                    count(*) filter(where status='IN_PROGRESS') "inProgress",
                    count(*) filter(where status='COMPLETED') completed
                from tickets where customer_id=(select id from customers where user_id=u.id)
                and deleted_at is null
            ) totals where u.id=?
            """, id);
    }

    @Override
    public Map<String, Object> dashboard(DateRange range) {
        return db.one("""
            with work as (select * from tickets where deleted_at is null
                and completed_at>=coalesce(?::date,'-infinity')::timestamp at time zone 'America/Guayaquil'
                and completed_at<coalesce(?::date+1,'infinity')::timestamp at time zone 'America/Guayaquil'),
            accounts as (select status,exists(select from sessions where user_id=u.id and expires_at>now()) online
                from staff u where deleted_at is null)
            select count(*) filter(where online) active, count(*) filter(where not online) inactive,
                count(*) filter(where status='BLOCKED') blocked,
                (select count(distinct register_id) from work) registers,
                (select count(distinct cashier_id) from work) cashiers,
                (select count(distinct manager_id) from work) managers,
                (select count(*) from work) attended from accounts
            """, range.from(), range.to());
    }
}
