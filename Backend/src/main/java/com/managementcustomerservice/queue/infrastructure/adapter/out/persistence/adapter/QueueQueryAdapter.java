package com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.queue.application.dto.query.TicketViewer;
import com.managementcustomerservice.queue.application.dto.view.AssignedCashierView;
import com.managementcustomerservice.queue.application.dto.view.CashRegisterView;
import com.managementcustomerservice.queue.application.dto.view.TicketView;
import com.managementcustomerservice.queue.application.port.out.QueueQueryPort;
import com.managementcustomerservice.queue.domain.model.RegisterOccupancy;
import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query.SearchPattern;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query.SqlPageReader;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
class QueueQueryAdapter implements QueueQueryPort {
    private static final String REGISTERS = """
        select r.id, r.name,
            case
                when s.id is null then 'AVAILABLE'
                when s.id = :session then 'CURRENT'
                when s.user_id = :account then 'PREVIOUS'
                else 'OCCUPIED'
            end as occupancy
        from registers r
        left join sessions s on s.id = r.session_id and s.expires_at > now()
        where r.deleted_at is null
            and r.name ilike :pattern escape '!'
        """;
    private static final String CASHIERS = """
        select a.register_id, s.id, s.username
        from assignments a
        join staff s on s.id = a.cashier_id
        where a.register_id in (:registers)
        order by a.slot
        """;
    private static final String TICKETS = """
        select t.id, t.code, t.type, t.status,
            t.customer_id, c.first_name || ' ' || c.last_name as customer_name,
            t.register_id, r.name as register_name,
            t.cashier_id, s.username as cashier_name
        from tickets t
        join customers c on c.id = t.customer_id
        left join registers r on r.id = t.register_id
        left join staff s on s.id = t.cashier_id
        where t.deleted_at is null
            and c.deleted_at is null
            and t.status = coalesce(cast(:status as varchar), t.status)
            and t.code ilike :pattern escape '!'
            and (:role in ('ADMIN', 'MANAGER')
                or (:role = 'CASHIER' and t.cashier_id = :account)
                or (:role = 'CUSTOMER' and c.user_id = :account))
        """;
    private final SqlPageReader pages;
    private final JdbcClient jdbc;

    @Override
    public PageResult<CashRegisterView> findRegisters(PageQuery query, UUID accountId, UUID sessionId) {
        var page = pages.read(RegisterRow.class, query, REGISTERS, "name",
            Map.of("session", sessionId, "account", accountId, "pattern", SearchPattern.containing(query.text())));
        var cashiers = findCashiers(page.rows().stream().map(RegisterRow::id).toList());
        var rows = page.rows().stream().map(row -> new CashRegisterView(row.id(), row.name(), row.occupancy(),
            cashiers.getOrDefault(row.id(), List.of()))).toList();
        return new PageResult<>(rows, page.page(), page.size(), page.total());
    }

    private Map<UUID, List<AssignedCashierView>> findCashiers(List<UUID> registers) {
        if (registers.isEmpty()) return Map.of();
        return jdbc.sql(CASHIERS).param("registers", registers).query(new DataClassRowMapper<>(AssignmentRow.class))
            .stream().collect(Collectors.groupingBy(AssignmentRow::registerId,
                Collectors.mapping(row -> new AssignedCashierView(row.id(), row.username()), Collectors.toList())));
    }

    @Override
    public PageResult<TicketView> findTickets(PageQuery query, TicketViewer viewer, TicketStatus status) {
        var values = new HashMap<String, Object>();
        values.put("status", status == null ? null : status.name());
        values.put("pattern", SearchPattern.containing(query.text()));
        values.put("role", viewer.role().name());
        values.put("account", viewer.accountId());
        return pages.read(TicketView.class, query, TICKETS, "id desc", values);
    }

    private record RegisterRow(UUID id, String name, RegisterOccupancy occupancy) {
    }

    private record AssignmentRow(UUID registerId, UUID id, String username) {
    }
}
