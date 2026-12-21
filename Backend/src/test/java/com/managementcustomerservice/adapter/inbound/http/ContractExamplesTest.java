package com.managementcustomerservice.adapter.inbound.http;

import com.managementcustomerservice.billing.adapter.BillingController;
import com.managementcustomerservice.billing.application.BillingService;
import com.managementcustomerservice.billing.application.Ledger;
import com.managementcustomerservice.billing.domain.Agreement;
import com.managementcustomerservice.customer.CustomerController;
import com.managementcustomerservice.customer.Customers;
import com.managementcustomerservice.identity.adapter.IdentityController;
import com.managementcustomerservice.identity.application.Accounts;
import com.managementcustomerservice.queue.adapter.QueueController;
import com.managementcustomerservice.queue.application.CounterPort;
import com.managementcustomerservice.queue.application.CounterService;
import com.managementcustomerservice.shared.adapter.Actor;
import com.managementcustomerservice.shared.application.Page;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ContractExamplesTest {
    private final JsonMapper json = JsonMapper.builder().build();
    private MockMvc mvc;

    @BeforeAll
    void bindControllers() {
        var actor = mock(Actor.class);
        when(actor.session()).thenReturn(UUID.randomUUID());
        when(actor.role()).thenReturn("CASHIER");
        var ledger = mock(Ledger.class);
        when(ledger.current(anyLong())).thenReturn(new Agreement(1, 2, 1, LocalDate.of(2030, 1, 1)));
        var queue = mock(CounterPort.class);
        var identity = mock(Accounts.class);
        var customers = mock(Customers.class);
        Page<Map<String,Object>> empty = new Page<>(List.of(), 0, 10, 0);
        when(ledger.list(any(), any())).thenReturn(empty);
        when(queue.registers(any())).thenReturn(empty);
        when(queue.tickets(any(), anyLong(), anyString(), isNull())).thenReturn(empty);
        when(identity.menu(any())).thenReturn(empty);
        when(identity.users(any())).thenReturn(empty);
        when(identity.cashiers(any())).thenReturn(empty);
        when(customers.search(anyInt(), anyInt(), isNull())).thenReturn(new Page<>(List.of(), 0, 10, 0));
        mvc = MockMvcBuilders.standaloneSetup(new IdentityController(identity), new CustomerController(customers),
                new QueueController(new CounterService(queue, actor)),
                new BillingController(new BillingService(ledger, actor)))
                .setControllerAdvice(new GlobalErrorHandler(json)).addFilters(new RequestLogFilter()).build();
    }

    Stream<Example> operations() throws Exception {
        try (var stream = getClass().getResourceAsStream("/static/openapi.yaml")) {
            var paths = YAMLMapper.builder().build().readTree(stream).get("paths");
            return paths.properties().stream().flatMap(path -> path.getValue().properties().stream()
                    .map(method -> new Example(path.getKey(), method.getKey(), method.getValue())));
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("operations")
    void documentedExampleReachesItsHandler(Example example) throws Exception {
        var operation = example.operation();
        var path = example.path().replaceAll("\\{[a-zA-Z]+}", "1");
        var builder = request(HttpMethod.valueOf(example.method().toUpperCase(java.util.Locale.ROOT)), path);
        var body = operation.at("/requestBody/content/application~1json/example");
        if (!body.isMissingNode()) builder.contentType("application/json").content(json.writeValueAsBytes(body));
        var response = mvc.perform(builder).andReturn().getResponse();
        int expected = operation.get("responses").propertyNames().stream().filter(k -> k.startsWith("2"))
                .mapToInt(Integer::parseInt).findFirst().orElseThrow();
        assertThat(response.getStatus()).as(example.toString()).isEqualTo(expected);
        String correlation = response.getHeader("X-Request-Id");
        assertThat(correlation).isNotBlank();
        if (expected == 204) {
            assertThat(response.getContentAsByteArray()).isEmpty();
            return;
        }
        JsonNode result = json.readTree(response.getContentAsByteArray());
        assertThat(result.at("/meta/requestId").asString()).isEqualTo(correlation);
        assertThat(result.has("error")).isFalse();
        if (operation.at("/responses/200/content/application~1json/example/data").isArray()) {
            assertThat(result.at("/meta/pagination/totalElements").asLong()).isZero();
            assertThat(result.get("data").isArray()).isTrue();
        }
    }

    record Example(String path, String method, JsonNode operation) {
        @Override public String toString() { return method + " " + path; }
    }
}
