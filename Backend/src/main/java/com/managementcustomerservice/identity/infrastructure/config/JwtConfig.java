package com.managementcustomerservice.identity.infrastructure.config;

import com.managementcustomerservice.identity.application.port.out.SessionRepositoryPort;
import com.managementcustomerservice.shared.domain.model.Role;
import com.managementcustomerservice.shared.infrastructure.adapter.out.security.TokenClaims;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Clock;
import java.util.Base64;
import java.util.UUID;

@Configuration(proxyBeanMethods = false)
class JwtConfig {
    private static final String ALGORITHM = "HmacSHA256";
    private static final int MIN_KEY_BYTES = 32;
    private static final OAuth2Error REVOKED = new OAuth2Error("invalid_token");

    @Bean
    SecretKey jwtKey(IdentityProperties properties) {
        byte[] secret = Base64.getDecoder().decode(properties.jwtKey());
        if (secret.length < MIN_KEY_BYTES) {
            throw new IllegalStateException("The JWT key must contain at least " + MIN_KEY_BYTES + " bytes");
        }
        return new SecretKeySpec(secret, ALGORITHM);
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey key, SessionRepositoryPort sessions, Clock clock) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
            JwtValidators.createDefaultWithIssuer(TokenClaims.ISSUER), token -> validateSession(token, sessions, clock)));
        return decoder;
    }

    private static OAuth2TokenValidatorResult validateSession(Jwt token, SessionRepositoryPort sessions, Clock clock) {
        boolean active = sessions.isActive(UUID.fromString(token.getId()), UUID.fromString(token.getSubject()),
            Role.valueOf(token.getClaimAsString(TokenClaims.ROLE)), clock.instant());
        return active ? OAuth2TokenValidatorResult.success() : OAuth2TokenValidatorResult.failure(REVOKED);
    }
}
