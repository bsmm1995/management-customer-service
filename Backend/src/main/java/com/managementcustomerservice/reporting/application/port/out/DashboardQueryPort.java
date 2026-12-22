package com.managementcustomerservice.reporting.application.port.out;

import com.managementcustomerservice.reporting.application.dto.view.DashboardMetricsView;
import com.managementcustomerservice.reporting.application.dto.view.TicketActivityView;
import com.managementcustomerservice.reporting.domain.model.ActivityGroup;
import com.managementcustomerservice.shared.application.dto.DateRange;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.application.dto.PageResult;

public interface DashboardQueryPort {
    DashboardMetricsView findMetrics(DateRange range);

    PageResult<TicketActivityView> findActivity(ActivityGroup group, DateRange range, PageQuery query);
}
