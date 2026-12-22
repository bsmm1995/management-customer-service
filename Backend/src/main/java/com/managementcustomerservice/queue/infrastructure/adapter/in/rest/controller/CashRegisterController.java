package com.managementcustomerservice.queue.infrastructure.adapter.in.rest.controller;

import com.managementcustomerservice.generated.api.CashRegistersApi;
import com.managementcustomerservice.generated.model.CashRegisterPageResponseDto;
import com.managementcustomerservice.generated.model.CashRegisterRequestDto;
import com.managementcustomerservice.generated.model.CashierAssignmentRequestDto;
import com.managementcustomerservice.generated.model.ResourceReferenceResponseDto;
import com.managementcustomerservice.queue.application.port.in.CashRegisterUseCase;
import com.managementcustomerservice.queue.infrastructure.adapter.in.rest.mapper.QueueRestMapper;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
class CashRegisterController implements CashRegistersApi {
    private final CashRegisterUseCase registers;
    private final QueueRestMapper mapper;
    private final ApiResponses responses;

    @Override
    public ResponseEntity<CashRegisterPageResponseDto> listCashRegisters(Integer page, Integer size, String search) {
        var result = registers.list(new PageQuery(page, size, search));
        return ResponseEntity.ok(new CashRegisterPageResponseDto(responses.metadata(result),
            mapper.toRegisterDtos(result.rows())));
    }

    @Override
    public ResponseEntity<ResourceReferenceResponseDto> createCashRegister(CashRegisterRequestDto request) {
        return responses.created(registers.create(request.getName()));
    }

    @Override
    public ResponseEntity<Void> updateCashRegister(UUID id, CashRegisterRequestDto request) {
        registers.rename(id, request.getName());
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> deleteCashRegister(UUID id) {
        registers.retire(id);
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> assignCashier(UUID id, CashierAssignmentRequestDto request) {
        registers.assignCashier(id, request.getCashierId());
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> unassignCashier(UUID id, UUID cashierId) {
        registers.releaseCashier(id, cashierId);
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> openCashRegister(UUID id) {
        registers.open(id);
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> closeCashRegister(UUID id) {
        registers.close(id);
        return responses.noContent();
    }
}
