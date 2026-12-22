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
 * Read models over tables of every module. They never change data.
 */
@Repository
@RequiredArgsConstructor
class DashboardQueryAdapter implements DashboardQueryPort {
    private static final String COMPLETED_IN_RANGE = """
         t.deleted_at is null
        and t.completed_at>=coalesce(cast(:from as date),'-infinity')::timestamp at time zone 'America/Guayaquil'
        and t.completed_at<coalesce(cast(:to as date)+1,'infinity')::timestamp at time zone 'America/Guayaquil'
        """;
    private static final String METRICS = "with work as (select * from tickets t where " + COMPLETED_IN_RANGE + """
        ), accounts as (select u.status,exists(select from sessions s where s.user_id=u.id and s.expires_at>now()) online
            from staff u where u.deleted_at is null)
        select count(*) filter(where online) active, count(*) filter(where not online) inactive,
            count(*) filter(where status='BLOCKED') blocked,
            (select count(distinct register_id) from work) registers,
            (select count(distinct cashier_id) from work) cashiers,
            (select count(distinct manager_id) from work) managers,
            (select count(*) from work) attended from accounts
        """;
    private static final String BY_REGISTER = "select e.id,e.name,count(t.id) attended from registers e"
        + " left join tickets t on t.register_id=e.id and" + COMPLETED_IN_RANGE
        + " where e.deleted_at is null group by e.id,e.name";
    private static final String BY_CASHIER = "select e.id,e.username as name,count(t.id) attended from staff e"
        + " left join tickets t on t.cashier_id=e.id and" + COMPLETED_IN_RANGE
        + " where e.role='CASHIER' and e.deleted_at is null group by e.id,e.username";
    private static final String BY_MANAGER = "select e.id,e.username as name,count(t.id) attended from staff e"
        + " left join tickets t on t.manager_id=e.id and" + COMPLETED_IN_RANGE
        + " where e.role='MANAGER' and e.deleted_at is null group by e.id,e.username";
    private static final String BUSIEST_FIRST = "attended desc,name";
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
