package com.managementcustomerservice.identity.application.dto.view;

import com.managementcustomerservice.shared.domain.model.Role;

import java.util.UUID;

public record ProfileView(UUID id, String username, String email, Role role, long attended, long pending,
                          long waiting, long inProgress, long completed) {
}
