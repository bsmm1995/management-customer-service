package com.managementcustomerservice.reporting.infrastructure.adapter.in.rest;

import com.managementcustomerservice.generated.model.ActivityGroupDto;
import com.managementcustomerservice.generated.model.DashboardMetricsDto;
import com.managementcustomerservice.generated.model.TicketActivityDto;
import com.managementcustomerservice.reporting.application.dto.DashboardMetricsView;
import com.managementcustomerservice.reporting.application.dto.TicketActivityView;
import com.managementcustomerservice.reporting.domain.model.ActivityGroup;

import org.mapstruct.Mapper;

import java.util.List;

@Mapper
interface ReportingRestMapper {
    ActivityGroup toDomain(ActivityGroupDto group);

    DashboardMetricsDto toDto(DashboardMetricsView metrics);

    List<TicketActivityDto> toDtos(List<TicketActivityView> activity);
}
