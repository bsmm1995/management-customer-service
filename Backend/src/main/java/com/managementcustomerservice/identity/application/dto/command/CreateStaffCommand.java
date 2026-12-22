package com.managementcustomerservice.identity.application.dto.command;

import com.managementcustomerservice.shared.domain.model.Role;

public record CreateStaffCommand(String username, String email, Role role, String password) {
}
