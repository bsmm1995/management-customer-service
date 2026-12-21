package com.managementcustomerservice.identity.adapter.outbound.security;

import com.managementcustomerservice.identity.application.port.TokenIssuer;
import com.managementcustomerservice.shared.adapter.outbound.security.TokenClaims;
import com.managementcustomerservice.shared.domain.Role;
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
public class JwtTokenIssuer implements TokenIssuer {
    private final JwtEncoder encoder;

    @Override
    public String issue(long user, Role role, UUID session, Instant issued, Instant expiry) {
        var claims = JwtClaimsSet.builder().issuer(TokenClaims.ISSUER).subject(Long.toString(user))
            .id(session.toString()).issuedAt(issued).expiresAt(expiry).claim(TokenClaims.ROLE, role.name()).build();
        var headers = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(headers, claims)).getTokenValue();
    }
}
