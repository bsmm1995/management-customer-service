package com.managementcustomerservice.configuration;

import com.managementcustomerservice.identity.application.port.AccountRepository;
import com.managementcustomerservice.identity.application.port.PasswordHasher;
import com.managementcustomerservice.identity.application.port.SessionRepository;
import com.managementcustomerservice.shared.adapter.inbound.http.GlobalErrorHandler;
import com.managementcustomerservice.shared.adapter.outbound.security.TokenClaims;
import com.managementcustomerservice.shared.domain.CommonError;
import com.managementcustomerservice.shared.domain.Role;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.UUID;

@Configuration(proxyBeanMethods = false)
class SecurityConfiguration {
    private static final String ADMINISTRATOR = "operator1";

    @Bean
    SecretKey key(@Value("${app.jwt-key}") String encoded) {
        byte[] secret = Base64.getDecoder().decode(encoded);
        if (secret.length < 32) throw new IllegalArgumentException("JWT_KEY must contain at least 32 bytes");
        return new SecretKeySpec(secret, "HmacSHA256");
    }

    @Bean
    JwtEncoder encoder(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    JwtDecoder decoder(SecretKey key, SessionRepository sessions) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).build();
        decoder.setJwtValidator(new org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator<>(
            JwtValidators.createDefaultWithIssuer(TokenClaims.ISSUER),
            jwt -> {
                String subject = jwt.getSubject();
                assert subject != null;
                String id = jwt.getId();
                assert id != null;
                return sessions.isActive(UUID.fromString(id), Long.parseLong(subject),
                    Role.valueOf(jwt.getClaimAsString(TokenClaims.ROLE)))
                    ? OAuth2TokenValidatorResult.success()
                    : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
            }));
        return decoder;
    }

    @Bean
    ApplicationRunner bootstrap(AccountRepository accounts, PasswordHasher passwords,
                                @Value("${app.admin-password}") String password,
                                @Value("${app.admin-email}") String email) {
        return args -> {
            if (!password.matches("^(?=.*[A-Z])(?=.*\\d).{12,30}$"))
                throw new IllegalArgumentException("Invalid bootstrap password");
            accounts.insertAdministratorIfAbsent(ADMINISTRATOR, email, passwords.hash(password));
        };
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http, GlobalErrorHandler errors) {
        return http.csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(routes -> routes
                .requestMatchers("/openapi.yaml", "/docs.html", "/webjars/swagger-ui/**",
                    "/api/v1/auth/login", "/api/v1/auth/forgot", "/api/v1/auth/reset",
                    "/api/v1/registration").permitAll()
                .requestMatchers("/api/v1/**").authenticated().anyRequest().denyAll())
            .oauth2ResourceServer(o -> o.jwt(jwt -> {
                })
                .authenticationEntryPoint((req, res, ex) -> errors.reject(res, CommonError.UNAUTHORIZED)))
            .exceptionHandling(e -> e.authenticationEntryPoint((req, res, ex) -> errors.reject(res, CommonError.UNAUTHORIZED))
                .accessDeniedHandler((req, res, ex) -> errors.reject(res, CommonError.ACCESS_DENIED)))
            .build();
    }
}
