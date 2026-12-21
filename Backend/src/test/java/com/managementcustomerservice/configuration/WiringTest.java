package com.managementcustomerservice.configuration;

import com.managementcustomerservice.customer.application.Customers;
import com.managementcustomerservice.identity.application.Accounts;
import jakarta.persistence.EntityManager;
import java.util.Base64;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.MapPropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class WiringTest {
    @Test
    void componentsResolveTheirPortsWithoutADatabase() {
        try (var context = new AnnotationConfigWebApplicationContext()) {
            context.setServletContext(new MockServletContext());
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of(
                "app.jwt-key", Base64.getEncoder().encodeToString(new byte[32]), "app.public-url", "https://example.org",
                "app.admin-password", "unused", "app.admin-email", "admin@example.org")));
            context.register(Infrastructure.class);
            context.refresh();
            assertThat(context.getBean(Accounts.class)).isNotNull();
            assertThat(context.getBean(Customers.class)).isNotNull();
            assertThat(context.getBean(SecurityFilterChain.class).getFilters()).isNotEmpty();
        }
    }

    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @ComponentScan({"com.managementcustomerservice.identity", "com.managementcustomerservice.customer",
        "com.managementcustomerservice.queue", "com.managementcustomerservice.billing",
        "com.managementcustomerservice.shared"})
    static class Infrastructure extends SecurityConfiguration {
        @Bean
        JdbcTemplate jdbc() {
            return mock(JdbcTemplate.class);
        }

        @Bean
        EntityManager entityManager() {
            return mock(EntityManager.class);
        }

        @Bean
        JavaMailSender mail() {
            return mock(JavaMailSender.class);
        }

        @Bean
        JsonMapper json() {
            return JsonMapper.builder().build();
        }
    }
}
