package com.managementcustomerservice.reporting.application.service;

import com.managementcustomerservice.reporting.application.dto.view.DashboardMetricsView;
import com.managementcustomerservice.reporting.application.dto.view.TicketActivityView;
import com.managementcustomerservice.reporting.application.port.in.DashboardUseCase;
import com.managementcustomerservice.reporting.application.port.out.DashboardQueryPort;
import com.managementcustomerservice.reporting.domain.model.ActivityGroup;
import com.managementcustomerservice.shared.application.dto.DateRange;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
class DashboardService implements DashboardUseCase {
    private final DashboardQueryPort queries;
    private final CurrentUserPort currentUser;

    @Override
    public DashboardMetricsView metrics(DateRange range) {
        currentUser.requireAnyRole(Role.ADMIN);
        return queries.findMetrics(range);
    }

    @Override
    public PageResult<TicketActivityView> activity(ActivityGroup group, DateRange range, PageQuery query) {
        currentUser.requireAnyRole(Role.ADMIN);
        return queries.findActivity(group, range, query);
    }
}
