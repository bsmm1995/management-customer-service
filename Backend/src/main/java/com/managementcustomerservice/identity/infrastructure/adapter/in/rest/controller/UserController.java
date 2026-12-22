package com.managementcustomerservice.identity.infrastructure.adapter.in.rest.controller;

import com.managementcustomerservice.generated.api.UsersApi;
import com.managementcustomerservice.generated.model.CashierPageResponseDto;
import com.managementcustomerservice.generated.model.CreateUserRequestDto;
import com.managementcustomerservice.generated.model.ResourceReferenceResponseDto;
import com.managementcustomerservice.generated.model.UpdateUserRequestDto;
import com.managementcustomerservice.generated.model.UserPageResponseDto;
import com.managementcustomerservice.identity.application.port.in.StaffManagementUseCase;
import com.managementcustomerservice.identity.infrastructure.adapter.in.rest.mapper.IdentityRestMapper;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
class UserController implements UsersApi {
    private final StaffManagementUseCase staff;
    private final IdentityRestMapper mapper;
    private final ApiResponses responses;

    @Override
    public ResponseEntity<UserPageResponseDto> listUsers(Integer page, Integer size, String search) {
        var result = staff.list(new PageQuery(page, size, search));
        return ResponseEntity.ok(new UserPageResponseDto(responses.metadata(result), mapper.toUserDtos(result.rows())));
    }

    @Override
    public ResponseEntity<CashierPageResponseDto> listCashiers(Integer page, Integer size, String search) {
        var result = staff.listCashiers(new PageQuery(page, size, search));
        return ResponseEntity.ok(new CashierPageResponseDto(responses.metadata(result), mapper.toCashierDtos(result.rows())));
    }

    @Override
    public ResponseEntity<ResourceReferenceResponseDto> createUser(CreateUserRequestDto request) {
        return responses.created(staff.create(mapper.toCommand(request)));
    }

    @Override
    public ResponseEntity<Void> updateUser(UUID id, UpdateUserRequestDto request) {
        staff.update(id, mapper.toCommand(request));
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> approveUser(UUID id) {
        staff.approve(id);
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> deleteUser(UUID id) {
        staff.retire(id);
        return responses.noContent();
    }
}
