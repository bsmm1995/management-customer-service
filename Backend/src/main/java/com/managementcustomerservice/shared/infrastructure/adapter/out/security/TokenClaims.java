package com.managementcustomerservice.shared.infrastructure.adapter.out.security;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TokenClaims {
    public static final String ISSUER = "customer-service";
    public static final String ROLE = "role";
}
