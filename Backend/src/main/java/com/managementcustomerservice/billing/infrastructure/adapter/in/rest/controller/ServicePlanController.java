package com.managementcustomerservice.billing.infrastructure.adapter.in.rest.controller;

import com.managementcustomerservice.billing.application.port.in.ServicePlanUseCase;
import com.managementcustomerservice.billing.infrastructure.adapter.in.rest.mapper.BillingRestMapper;
import com.managementcustomerservice.generated.api.ServicePlansApi;
import com.managementcustomerservice.generated.model.ResourceReferenceResponseDto;
import com.managementcustomerservice.generated.model.ServicePlanPageResponseDto;
import com.managementcustomerservice.generated.model.ServicePlanRequestDto;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
class ServicePlanController implements ServicePlansApi {
    private final ServicePlanUseCase plans;
    private final BillingRestMapper mapper;
    private final ApiResponses responses;

    @Override
    public ResponseEntity<ServicePlanPageResponseDto> listServicePlans(Integer page, Integer size, String search) {
        var result = plans.list(new PageQuery(page, size, search));
        return ResponseEntity.ok(new ServicePlanPageResponseDto(responses.metadata(result),
            mapper.toPlanDtos(result.rows())));
    }

    @Override
    public ResponseEntity<ResourceReferenceResponseDto> createServicePlan(ServicePlanRequestDto request) {
        return responses.created(plans.create(mapper.toCommand(request)));
    }

    @Override
    public ResponseEntity<Void> updateServicePlan(UUID id, ServicePlanRequestDto request) {
        plans.update(id, mapper.toCommand(request));
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> deleteServicePlan(UUID id) {
        plans.retire(id);
        return responses.noContent();
    }
}
