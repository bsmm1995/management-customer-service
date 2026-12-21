package com.managementcustomerservice;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import com.managementcustomerservice.adapter.inbound.http.ErrorDto;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SecurityTest {
    @LocalServerPort
    int port;

    @Test
    void healthExposesOnlyStatus() throws Exception {
        var response = get("/actuator/health");
        assertEquals(200, response.statusCode());
        assertEquals("{\"status\":\"UP\"}", response.body());
    }

    @Test
    void otherPathsAreForbidden() throws Exception {
        var response = get("/private");
        assertEquals(403, response.statusCode());
        var id = response.headers().firstValue("X-Request-Id").orElseThrow();
        var error = JsonMapper.builder().build().readValue(response.body(), ErrorDto.class);
        assertEquals(new ErrorDto(403, "FORBIDDEN", "Forbidden", id), error);
    }

    private HttpResponse<String> get(String path) throws Exception {
        var uri = URI.create("http://127.0.0.1:" + port + path);
        try (var client = HttpClient.newHttpClient()) {
            return client.send(HttpRequest.newBuilder(uri).build(), HttpResponse.BodyHandlers.ofString());
        }
    }
}
