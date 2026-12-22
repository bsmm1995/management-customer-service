package com.managementcustomerservice.shared.infrastructure.adapter.in.rest.error;

import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import tools.jackson.databind.json.JsonMapper;

@Configuration(proxyBeanMethods = false)
class MalformedRequestConfig {
    /**
     * Runs after the customizers of Spring Boot. The last valve added is the first one to report.
     */
    @Bean
    @Order
    WebServerFactoryCustomizer<TomcatServletWebServerFactory> malformedRequests(ProblemFactory problems, JsonMapper json) {
        return factory -> factory.addContextCustomizers(context ->
            context.getParent().getPipeline().addValve(new MalformedRequestValve(problems, json)));
    }
}
