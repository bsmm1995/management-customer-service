package com.managementcustomerservice.identity.application.dto.command;

import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.shared.domain.model.Role;

public record UpdateStaffCommand(String username, String email, Role role, AccountStatus status) {
}
