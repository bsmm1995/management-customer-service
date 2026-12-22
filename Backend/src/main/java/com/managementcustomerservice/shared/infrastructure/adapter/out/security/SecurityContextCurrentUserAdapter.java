package com.managementcustomerservice.shared.infrastructure.adapter.out.security;

import com.managementcustomerservice.shared.application.port.out.CurrentUserPort;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.domain.model.Role;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

@Component
class SecurityContextCurrentUserAdapter implements CurrentUserPort {
    @Override
    public long id() {
        return Long.parseLong(token().getSubject());
    }

    @Override
    public UUID sessionId() {
        return UUID.fromString(token().getId());
    }

    @Override
    public Role role() {
        return Role.valueOf(token().getClaimAsString(TokenClaims.ROLE));
    }

    @Override
    public void requireAnyRole(Role... roles) {
        BusinessException.require(Set.of(roles).contains(role()), CommonError.ACCESS_DENIED);
    }

    private static Jwt token() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt token) return token;
        throw new BusinessException(CommonError.UNAUTHORIZED);
    }
}
