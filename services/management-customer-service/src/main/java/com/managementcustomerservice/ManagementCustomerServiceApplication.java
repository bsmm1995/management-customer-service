package com.managementcustomerservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.ReactiveUserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = ReactiveUserDetailsServiceAutoConfiguration.class)
public class ManagementCustomerServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ManagementCustomerServiceApplication.class, args);
    }
}
