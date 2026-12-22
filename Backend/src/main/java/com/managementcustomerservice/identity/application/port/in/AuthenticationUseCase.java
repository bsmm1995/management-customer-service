package com.managementcustomerservice.identity.application.port.in;

import com.managementcustomerservice.identity.application.dto.view.IssuedToken;

public interface AuthenticationUseCase {
    IssuedToken login(String username, String password);

    void logout();
}
