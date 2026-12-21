package com.managementcustomerservice.shared.infrastructure.adapter.in.rest;

import com.managementcustomerservice.shared.infrastructure.config.RequestLimitProperties;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * Web layer of every module with its use cases replaced, so the contract and the security rules run for real.
 */
@TestConfiguration
@EnableConfigurationProperties(RequestLimitProperties.class)
@ComponentScan({"com.managementcustomerservice.*.infrastructure.adapter.in.rest",
    "com.managementcustomerservice.shared.infrastructure.config"})
class RestTestApplication {
}
