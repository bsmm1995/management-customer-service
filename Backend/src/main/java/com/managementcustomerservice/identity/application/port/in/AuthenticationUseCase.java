package com.managementcustomerservice.identity.application.port.in;

import com.managementcustomerservice.identity.application.dto.view.IssuedToken;
import com.managementcustomerservice.identity.application.dto.view.OpenedSession;

public interface AuthenticationUseCase {
    OpenedSession login(String username, String password);

    /**
     * Issues another token for a session that is still open. It does not extend the session.
     */
    IssuedToken restore(String secret);

    void logout();
}
