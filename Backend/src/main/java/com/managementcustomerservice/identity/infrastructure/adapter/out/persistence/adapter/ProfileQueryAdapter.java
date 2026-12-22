package com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.adapter;

import com.managementcustomerservice.identity.application.dto.view.MenuEntryView;
import com.managementcustomerservice.identity.application.dto.view.ProfileView;
import com.managementcustomerservice.identity.application.port.out.ProfileQueryPort;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.domain.model.Role;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query.SqlPageReader;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class ProfileQueryAdapter implements ProfileQueryPort {
    private static final String PROFILE = """
        select u.id, u.username, u.email, u.role, totals.waiting, totals.in_progress, totals.completed,
            (select count(*) from tickets t
             where t.deleted_at is null
                and t.status = 'COMPLETED'
                and t.completed_at >= date_trunc('day', now(), 'America/Guayaquil')
                and (u.role = 'ADMIN' or t.manager_id = u.id or t.cashier_id = u.id)) as attended,
            (select count(*) from staff p
             where p.status = 'PENDING'
                and p.deleted_at is null
                and (u.role = 'ADMIN' or p.created_by = u.id)) as pending
        from staff u
        cross join lateral (
            select count(*) filter (where status = 'WAITING') as waiting,
                count(*) filter (where status = 'IN_PROGRESS') as in_progress,
                count(*) filter (where status = 'COMPLETED') as completed
            from tickets
            where customer_id = (select id from customers where user_id = u.id)
                and deleted_at is null
        ) totals
        where u.id = :id
        """;
    private static final String MENU = "select path, position from menu where role = :role";
    private final JdbcClient jdbc;
    private final SqlPageReader pages;

    @Override
    public ProfileView findProfile(UUID accountId) {
        return jdbc.sql(PROFILE).param("id", accountId).query(new DataClassRowMapper<>(ProfileView.class)).single();
    }

    @Override
    public PageResult<MenuEntryView> findMenu(PageQuery query, Role role) {
        return pages.read(MenuEntryView.class, query, MENU, "position", Map.of("role", role.name()));
    }
}
