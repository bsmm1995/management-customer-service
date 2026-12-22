package com.managementcustomerservice.shared.infrastructure.config;

import com.managementcustomerservice.generated.api.AuthenticationApi;
import com.managementcustomerservice.generated.api.CustomersApi;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Operations available without a session.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PublicEndpoints {
    public static final List<String> OPERATIONS = List.of(AuthenticationApi.PATH_LOGIN,
        AuthenticationApi.PATH_REQUEST_PASSWORD_RESET, AuthenticationApi.PATH_RESET_PASSWORD,
        CustomersApi.PATH_REGISTER_CUSTOMER);
    static final List<String> MONITORING = List.of("health", "info", "metrics", "prometheus");
    static final List<String> DOCUMENTATION = List.of("/openapi.yaml", "/docs.html", "/docs.js", "/webjars/**");
}
