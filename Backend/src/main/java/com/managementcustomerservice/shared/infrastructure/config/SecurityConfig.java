package com.managementcustomerservice.shared.infrastructure.config;

import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.domain.model.Role;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.error.ProblemWriter;
import com.managementcustomerservice.shared.infrastructure.adapter.out.security.TokenClaims;
import jakarta.servlet.DispatcherType;
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

@Configuration(proxyBeanMethods = false)
class SecurityConfig {
    private static final String API = "/api/v1/**";
    private static final String ROLE_PREFIX = "ROLE_";

    /**
     * Probes and metrics are read by platform tools that hold no account. Health hides its details from them.
     */
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    SecurityFilterChain actuatorFilterChain(HttpSecurity http, ProblemWriter problems) {
        return stateless(http.securityMatcher(EndpointRequest.toAnyEndpoint()), problems)
            .authorizeHttpRequests(routes -> routes
                .requestMatchers(EndpointRequest.toLinks()).permitAll()
                .requestMatchers(EndpointRequest.to(PublicEndpoints.MONITORING.toArray(String[]::new))).permitAll()
                .anyRequest().hasRole(Role.ADMIN.name()))
            .build();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, ProblemWriter problems) {
        return stateless(http, problems)
            .authorizeHttpRequests(routes -> routes
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(HttpMethod.POST, PublicEndpoints.OPERATIONS.toArray(String[]::new)).permitAll()
                .requestMatchers(HttpMethod.POST, PublicEndpoints.SESSION).permitAll()
                .requestMatchers(HttpMethod.GET, PublicEndpoints.DOCUMENTATION.toArray(String[]::new)).permitAll()
                .requestMatchers(API).authenticated()
                .anyRequest().denyAll())
            .build();
    }

    private static HttpSecurity stateless(HttpSecurity http, ProblemWriter problems) {
        AuthenticationEntryPoint unauthorized = (request, response, _) ->
            problems.write(request, response, CommonError.UNAUTHORIZED);
        AccessDeniedHandler denied = (request, response, _) ->
            problems.write(request, response, CommonError.ACCESS_DENIED);
        return http.csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.jwtAuthenticationConverter(roleConverter()))
                .authenticationEntryPoint(unauthorized).accessDeniedHandler(denied))
            .exceptionHandling(handling -> handling.authenticationEntryPoint(unauthorized).accessDeniedHandler(denied));
    }

    private static JwtAuthenticationConverter roleConverter() {
        var authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName(TokenClaims.ROLE);
        authorities.setAuthorityPrefix(ROLE_PREFIX);
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }
}
