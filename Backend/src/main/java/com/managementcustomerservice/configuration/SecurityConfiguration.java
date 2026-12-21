package com.managementcustomerservice.configuration;

import com.managementcustomerservice.adapter.inbound.http.GlobalErrorHandler;
import com.managementcustomerservice.shared.adapter.Database;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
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
    JwtDecoder decoder(SecretKey key, Database db) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).build();
        decoder.setJwtValidator(new org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator<>(
            JwtValidators.createDefaultWithIssuer("customer-service"),
            jwt -> db.exists("""
                select exists(select 1 from sessions s join staff u on u.id=s.user_id
                where s.id=? and s.expires_at>now() and u.id=? and u.role=? and u.status='ACTIVE'
                and u.deleted_at is null)
                """, UUID.fromString(jwt.getId()), Long.valueOf(jwt.getSubject()), jwt.getClaimAsString("role"))
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"))));
        return decoder;
    }

    @Bean
    PasswordEncoder passwords() {
        return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    @Bean
    ApplicationRunner bootstrap(Database db, PasswordEncoder passwords, @Value("${app.admin-password}") String password,
                                @Value("${app.admin-email}") String email) {
        return args -> {
            if (!password.matches("^(?=.*[A-Z])(?=.*[0-9]).{12,30}$"))
                throw new IllegalArgumentException("Invalid bootstrap password");
            db.update("""
                insert into staff(username,email,password_hash,role,status)
                values('operator1',?,?,'ADMIN','ACTIVE') on conflict do nothing
                """, email, passwords.encode(password));
        };
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http, GlobalErrorHandler errors) throws Exception {
        return http.csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(routes -> routes
                .requestMatchers("/openapi.yaml", "/docs.html", "/webjars/swagger-ui/**",
                    "/api/v1/auth/login", "/api/v1/auth/forgot", "/api/v1/auth/reset",
                    "/api/v1/registration").permitAll()
                .requestMatchers("/api/v1/**").authenticated().anyRequest().denyAll())
            .oauth2ResourceServer(o -> o.jwt(jwt -> {
                })
                .authenticationEntryPoint((req, res, ex) -> errors.reject(res, 401)))
            .exceptionHandling(e -> e.authenticationEntryPoint((req, res, ex) -> errors.reject(res, 401))
                .accessDeniedHandler((req, res, ex) -> errors.reject(res, 403)))
            .build();
    }
}
