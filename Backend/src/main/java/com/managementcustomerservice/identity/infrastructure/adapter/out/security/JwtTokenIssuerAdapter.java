package com.managementcustomerservice.identity.infrastructure.adapter.out.security;

import com.managementcustomerservice.identity.application.port.out.TokenIssuerPort;
import com.managementcustomerservice.shared.domain.model.Role;
import com.managementcustomerservice.shared.infrastructure.adapter.out.security.TokenClaims;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class JwtTokenIssuerAdapter implements TokenIssuerPort {
    private final JwtEncoder encoder;

    @Override
    public String issue(long accountId, Role role, UUID sessionId, Instant issuedAt, Instant expiresAt) {
        var claims = JwtClaimsSet.builder().issuer(TokenClaims.ISSUER).subject(Long.toString(accountId))
            .id(sessionId.toString()).issuedAt(issuedAt).expiresAt(expiresAt).claim(TokenClaims.ROLE, role.name()).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
