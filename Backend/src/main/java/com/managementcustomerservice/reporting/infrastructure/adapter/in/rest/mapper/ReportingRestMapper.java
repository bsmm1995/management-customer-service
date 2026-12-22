package com.managementcustomerservice.reporting.infrastructure.adapter.in.rest.mapper;

import com.managementcustomerservice.generated.model.ActivityGroupDto;
import com.managementcustomerservice.generated.model.DashboardMetricsDto;
import com.managementcustomerservice.generated.model.TicketActivityDto;
import com.managementcustomerservice.reporting.application.dto.view.DashboardMetricsView;
import com.managementcustomerservice.reporting.application.dto.view.TicketActivityView;
import com.managementcustomerservice.reporting.domain.model.ActivityGroup;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface ReportingRestMapper {
    ActivityGroup toDomain(ActivityGroupDto group);

    DashboardMetricsDto toDto(DashboardMetricsView metrics);

    List<TicketActivityDto> toDtos(List<TicketActivityView> activity);
}
