package com.managementcustomerservice.shared.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Tickets, contracts and reports follow the Ecuadorian calendar day.
 */
@Configuration(proxyBeanMethods = false)
class ClockConfig {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("America/Guayaquil");

    @Bean
    Clock clock() {
        return Clock.system(BUSINESS_ZONE);
    }
}
