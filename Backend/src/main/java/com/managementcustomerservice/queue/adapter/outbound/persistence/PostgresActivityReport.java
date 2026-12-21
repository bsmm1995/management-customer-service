package com.managementcustomerservice.queue.adapter.outbound.persistence;

import com.managementcustomerservice.queue.application.ActivityView;
import com.managementcustomerservice.queue.application.port.ActivityReport;
import com.managementcustomerservice.queue.domain.ActivityGroup;
import com.managementcustomerservice.shared.adapter.outbound.persistence.Database;
import com.managementcustomerservice.shared.application.DateRange;
import com.managementcustomerservice.shared.application.Page;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.shared.domain.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
class PostgresActivityReport implements ActivityReport {
    private static final String COMPLETED = """
         and t.deleted_at is null
        and t.completed_at>=coalesce(?::date,'-infinity')::timestamp at time zone 'America/Guayaquil'
        and t.completed_at<coalesce(?::date+1,'infinity')::timestamp at time zone 'America/Guayaquil'
        """;
    private final Database db;

    @Override
    public Page<ActivityView> completedTickets(ActivityGroup group, DateRange range, Search query) {
        String source = switch (group) {
            case REGISTER -> """
                select e.id,e.name,count(t.id) attended from registers e
                left join tickets t on t.register_id=e.id %s where e.deleted_at is null group by e.id,e.name
                """;
            case CASHIER -> staff("cashier_id", Role.CASHIER);
            case MANAGER -> staff("manager_id", Role.MANAGER);
        };
        return db.page(ActivityView.class, query, "attended desc,name", source.formatted(COMPLETED), range.from(), range.to());
    }

    private static String staff(String column, Role role) {
        return "select e.id,e.username \"name\",count(t.id) attended from staff e left join tickets t on t." + column
            + "=e.id %s where e.role='" + role + "' and e.deleted_at is null group by e.id,e.username";
    }
}
