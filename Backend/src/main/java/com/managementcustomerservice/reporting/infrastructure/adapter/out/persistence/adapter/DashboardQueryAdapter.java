package com.managementcustomerservice.reporting.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.reporting.application.dto.view.DashboardMetricsView;
import com.managementcustomerservice.reporting.application.dto.view.TicketActivityView;
import com.managementcustomerservice.reporting.application.port.out.DashboardQueryPort;
import com.managementcustomerservice.reporting.domain.model.ActivityGroup;
import com.managementcustomerservice.shared.application.dto.DateRange;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query.SqlPageReader;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

/**
 * Reads the tables of other modules directly, because the totals cross all of them.
 */
@Repository
@RequiredArgsConstructor
class DashboardQueryAdapter implements DashboardQueryPort {
    private static final String COMPLETED_IN_RANGE = """
        t.deleted_at is null
            and t.status = 'COMPLETED'
            and t.completed_at >= coalesce(cast(:from as date), '-infinity')::timestamp at time zone 'America/Guayaquil'
            and t.completed_at < coalesce(cast(:to as date) + 1, 'infinity')::timestamp at time zone 'America/Guayaquil'
        """;
    private static final String METRICS = """
        with work as (
            select t.register_id, t.cashier_id, t.manager_id
            from tickets t
            where %s
        ), accounts as (
            select u.status,
                exists(select from sessions s where s.user_id = u.id and s.expires_at > now()) as online
            from staff u
            where u.deleted_at is null
        )
        select count(*) filter (where online) as active,
            count(*) filter (where not online) as inactive,
            count(*) filter (where status = 'BLOCKED') as blocked,
            (select count(distinct register_id) from work) as registers,
            (select count(distinct cashier_id) from work) as cashiers,
            (select count(distinct manager_id) from work) as managers,
            (select count(*) from work) as attended
        from accounts
        """.formatted(COMPLETED_IN_RANGE);
    private static final String BY_REGISTER = """
        select r.id, r.name, count(t.id) as attended
        from registers r
        left join tickets t on t.register_id = r.id and %s
        where r.deleted_at is null
        group by r.id, r.name
        """.formatted(COMPLETED_IN_RANGE);
    private static final String BY_STAFF = """
        select u.id, u.username as name, count(t.id) as attended
        from staff u
        left join tickets t on t.%s = u.id and %s
        where u.role = '%s' and u.deleted_at is null
        group by u.id, u.username
        """;
    private static final String BY_CASHIER = BY_STAFF.formatted("cashier_id", COMPLETED_IN_RANGE, "CASHIER");
    private static final String BY_MANAGER = BY_STAFF.formatted("manager_id", COMPLETED_IN_RANGE, "MANAGER");
    private static final String BUSIEST_FIRST = "attended desc, name";
    private final JdbcClient jdbc;
    private final SqlPageReader pages;

    @Override
    public DashboardMetricsView findMetrics(DateRange range) {
        return jdbc.sql(METRICS).params(values(range)).query(new DataClassRowMapper<>(DashboardMetricsView.class)).single();
    }

    @Override
    public PageResult<TicketActivityView> findActivity(ActivityGroup group, DateRange range, PageQuery query) {
        String statement = switch (group) {
            case REGISTER -> BY_REGISTER;
            case CASHIER -> BY_CASHIER;
            case MANAGER -> BY_MANAGER;
        };
        return pages.read(TicketActivityView.class, query, statement, BUSIEST_FIRST, values(range));
    }

    private static Map<String, Object> values(DateRange range) {
        var values = new HashMap<String, Object>();
        values.put("from", range.from());
        values.put("to", range.to());
        return values;
    }
}
