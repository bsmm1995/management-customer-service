package com.managementcustomerservice.shared.application.port.out;

import com.managementcustomerservice.shared.domain.model.Role;

import java.util.UUID;

public interface CurrentUserPort {
    long id();

    UUID sessionId();

    Role role();

    void requireAnyRole(Role... roles);
}
