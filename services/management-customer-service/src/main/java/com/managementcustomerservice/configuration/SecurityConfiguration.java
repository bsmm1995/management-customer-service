package com.managementcustomerservice.configuration;

import com.managementcustomerservice.adapter.inbound.http.GlobalErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration(proxyBeanMethods = false)
class SecurityConfiguration {
    @Bean
    SecurityWebFilterChain filterChain(ServerHttpSecurity http, GlobalErrorHandler errors) {
        return http.authorizeExchange(routes -> routes
                .pathMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                .anyExchange().denyAll())
                .exceptionHandling(config -> config
                        .authenticationEntryPoint((exchange, ignored) -> errors.write(exchange, HttpStatus.FORBIDDEN))
                        .accessDeniedHandler((exchange, ignored) -> errors.write(exchange, HttpStatus.FORBIDDEN)))
                .csrf(config -> config.accessDeniedHandler(
                        (exchange, ignored) -> errors.write(exchange, HttpStatus.FORBIDDEN)))
                .build();
    }
}
