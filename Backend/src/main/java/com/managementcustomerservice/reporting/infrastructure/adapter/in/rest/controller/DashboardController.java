package com.managementcustomerservice.reporting.infrastructure.adapter.in.rest.controller;

import com.managementcustomerservice.generated.api.DashboardApi;
import com.managementcustomerservice.generated.model.ActivityGroupDto;
import com.managementcustomerservice.generated.model.DashboardMetricsResponseDto;
import com.managementcustomerservice.generated.model.TicketActivityPageResponseDto;
import com.managementcustomerservice.reporting.application.port.in.DashboardUseCase;
import com.managementcustomerservice.reporting.infrastructure.adapter.in.rest.mapper.ReportingRestMapper;
import com.managementcustomerservice.shared.application.dto.DateRange;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
class DashboardController implements DashboardApi {
    private final DashboardUseCase dashboard;
    private final ReportingRestMapper mapper;
    private final ApiResponses responses;

    @Override
    public ResponseEntity<DashboardMetricsResponseDto> getDashboardMetrics(LocalDate from, LocalDate to) {
        var metrics = dashboard.metrics(new DateRange(from, to));
        return ResponseEntity.ok(new DashboardMetricsResponseDto(responses.metadata(), mapper.toDto(metrics)));
    }

    @Override
    public ResponseEntity<TicketActivityPageResponseDto> listTicketActivity(ActivityGroupDto group, LocalDate from,
                                                                            LocalDate to, Integer page, Integer size) {
        var result = dashboard.activity(mapper.toDomain(group), new DateRange(from, to), new PageQuery(page, size));
        return ResponseEntity.ok(new TicketActivityPageResponseDto(responses.metadata(result),
            mapper.toDtos(result.rows())));
    }
}
