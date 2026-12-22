package com.managementcustomerservice.identity.infrastructure.adapter.in.rest.mapper;

import com.managementcustomerservice.generated.model.CashierDto;
import com.managementcustomerservice.generated.model.CreateUserRequestDto;
import com.managementcustomerservice.generated.model.MenuEntryDto;
import com.managementcustomerservice.generated.model.ProfileDto;
import com.managementcustomerservice.generated.model.StaffRoleDto;
import com.managementcustomerservice.generated.model.UpdateUserRequestDto;
import com.managementcustomerservice.generated.model.UserDto;
import com.managementcustomerservice.identity.application.dto.command.CreateStaffCommand;
import com.managementcustomerservice.identity.application.dto.command.UpdateStaffCommand;
import com.managementcustomerservice.identity.application.dto.view.CashierView;
import com.managementcustomerservice.identity.application.dto.view.MenuEntryView;
import com.managementcustomerservice.identity.application.dto.view.ProfileView;
import com.managementcustomerservice.identity.application.dto.view.UserView;
import com.managementcustomerservice.shared.domain.model.Role;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;

import java.util.List;

@Mapper
public interface IdentityRestMapper {
    CreateStaffCommand toCommand(CreateUserRequestDto request);

    UpdateStaffCommand toCommand(UpdateUserRequestDto request);

    ProfileDto toDto(ProfileView profile);

    List<UserDto> toUserDtos(List<UserView> users);

    List<CashierDto> toCashierDtos(List<CashierView> cashiers);

    List<MenuEntryDto> toMenuDtos(List<MenuEntryView> entries);

    @ValueMapping(source = "ADMIN", target = MappingConstants.THROW_EXCEPTION)
    @ValueMapping(source = "CUSTOMER", target = MappingConstants.THROW_EXCEPTION)
    StaffRoleDto toStaffRole(Role role);
}
