package com.managementcustomerservice.shared.infrastructure.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Limits applied to anonymous operations by client address, and to every request body.
 */
@Validated
@ConfigurationProperties("app.request-limits")
public record RequestLimitProperties(@Min(1) @DefaultValue("20") int attempts,
                                     @NotNull @DefaultValue("1m") Duration period,
                                     @NotNull @DefaultValue("64KB") DataSize maxBodySize) {
}
