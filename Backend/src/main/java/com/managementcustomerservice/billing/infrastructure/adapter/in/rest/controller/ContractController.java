package com.managementcustomerservice.billing.infrastructure.adapter.in.rest.controller;

import com.managementcustomerservice.billing.application.port.in.ContractUseCase;
import com.managementcustomerservice.billing.infrastructure.adapter.in.rest.mapper.BillingRestMapper;
import com.managementcustomerservice.generated.api.ContractsApi;
import com.managementcustomerservice.generated.model.CancelContractRequestDto;
import com.managementcustomerservice.generated.model.ChangePaymentMethodRequestDto;
import com.managementcustomerservice.generated.model.ChangePlanRequestDto;
import com.managementcustomerservice.generated.model.ContractPageResponseDto;
import com.managementcustomerservice.generated.model.CreateContractRequestDto;
import com.managementcustomerservice.generated.model.ResourceReferenceResponseDto;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
class ContractController implements ContractsApi {
    private final ContractUseCase contracts;
    private final BillingRestMapper mapper;
    private final ApiResponses responses;

    @Override
    public ResponseEntity<ContractPageResponseDto> listContracts(Integer page, Integer size, String search, UUID customerId) {
        var result = contracts.list(new PageQuery(page, size, search), customerId);
        return ResponseEntity.ok(new ContractPageResponseDto(responses.metadata(result),
            mapper.toContractDtos(result.rows())));
    }

    @Override
    public ResponseEntity<ResourceReferenceResponseDto> createContract(CreateContractRequestDto request) {
        return responses.created(contracts.sign(request.getTicketId(), mapper.toTerms(request)));
    }

    @Override
    public ResponseEntity<ResourceReferenceResponseDto> changeContractPlan(UUID id, ChangePlanRequestDto request) {
        UUID renewal = contracts.changePlan(id, request.getTicketId(), request.getServiceId());
        return ResponseEntity.ok(responses.reference(renewal));
    }

    @Override
    public ResponseEntity<Void> changeContractPaymentMethod(UUID id, ChangePaymentMethodRequestDto request) {
        contracts.changePaymentMethod(id, request.getTicketId(), request.getMethodId());
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> cancelContract(UUID id, CancelContractRequestDto request) {
        contracts.cancel(id, request.getTicketId());
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> archiveContract(UUID id) {
        contracts.archive(id);
        return responses.noContent();
    }
}
