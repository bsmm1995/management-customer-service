package com.managementcustomerservice.identity.infrastructure.adapter.in.rest.controller;

import com.managementcustomerservice.generated.api.ProfileApi;
import com.managementcustomerservice.generated.model.MenuEntryPageResponseDto;
import com.managementcustomerservice.generated.model.ProfileResponseDto;
import com.managementcustomerservice.identity.application.port.in.ProfileUseCase;
import com.managementcustomerservice.identity.infrastructure.adapter.in.rest.mapper.IdentityRestMapper;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class ProfileController implements ProfileApi {
    private final ProfileUseCase profiles;
    private final IdentityRestMapper mapper;
    private final ApiResponses responses;

    @Override
    public ResponseEntity<ProfileResponseDto> getProfile() {
        return ResponseEntity.ok(new ProfileResponseDto(responses.metadata(), mapper.toDto(profiles.current())));
    }

    @Override
    public ResponseEntity<MenuEntryPageResponseDto> listMenuEntries(Integer page, Integer size) {
        var result = profiles.menu(new PageQuery(page, size));
        return ResponseEntity.ok(new MenuEntryPageResponseDto(responses.metadata(result), mapper.toMenuDtos(result.rows())));
    }
}
