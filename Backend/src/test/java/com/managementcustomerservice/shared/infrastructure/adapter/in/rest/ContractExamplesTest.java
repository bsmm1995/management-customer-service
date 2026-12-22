package com.managementcustomerservice.shared.infrastructure.adapter.in.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import com.managementcustomerservice.billing.application.port.in.ContractUseCase;
import com.managementcustomerservice.billing.application.port.in.PaymentMethodUseCase;
import com.managementcustomerservice.billing.application.port.in.PaymentUseCase;
import com.managementcustomerservice.billing.application.port.in.ServicePlanUseCase;
import com.managementcustomerservice.customer.application.dto.view.CustomerView;
import com.managementcustomerservice.customer.application.port.in.CustomerManagementUseCase;
import com.managementcustomerservice.customer.application.port.in.CustomerRegistrationUseCase;
import com.managementcustomerservice.customer.domain.model.CustomerStatus;
import com.managementcustomerservice.identity.application.dto.view.IssuedToken;
import com.managementcustomerservice.identity.application.dto.view.OpenedSession;
import com.managementcustomerservice.identity.application.dto.view.ProfileView;
import com.managementcustomerservice.identity.application.port.in.AuthenticationUseCase;
import com.managementcustomerservice.identity.application.port.in.PasswordRecoveryUseCase;
import com.managementcustomerservice.identity.application.port.in.ProfileUseCase;
import com.managementcustomerservice.identity.application.port.in.StaffManagementUseCase;
import com.managementcustomerservice.queue.application.port.in.CashRegisterUseCase;
import com.managementcustomerservice.queue.application.port.in.TicketUseCase;
import com.managementcustomerservice.reporting.application.dto.view.DashboardMetricsView;
import com.managementcustomerservice.reporting.application.port.in.DashboardUseCase;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.domain.model.Role;
import com.managementcustomerservice.shared.infrastructure.config.PublicEndpoints;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;

@WebMvcTest
@Import(RestTestApplication.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@MockitoBean(types = {AuthenticationUseCase.class, PasswordRecoveryUseCase.class, StaffManagementUseCase.class,
    ProfileUseCase.class, CustomerRegistrationUseCase.class, CustomerManagementUseCase.class, CashRegisterUseCase.class,
    TicketUseCase.class, ContractUseCase.class, PaymentUseCase.class, ServicePlanUseCase.class, PaymentMethodUseCase.class,
    DashboardUseCase.class, JwtDecoder.class})
class ContractExamplesTest {
    private static final UUID ID = UUID.randomUUID();
    private static final CustomerView CUSTOMER = new CustomerView(ID, "Ana", "Mora", "0912345678", "ana@example.org",
        "0991234567", "Sample street and number 10", "Next to the sample park", CustomerStatus.ACTIVE);
    private final JsonMapper json = JsonMapper.builder().build();
    @Autowired
    private MockMvc mvc;
    @Autowired
    private AuthenticationUseCase authentication;
    @Autowired
    private StaffManagementUseCase staff;
    @Autowired
    private ProfileUseCase profiles;
    @Autowired
    private CustomerManagementUseCase customers;
    @Autowired
    private CashRegisterUseCase registers;
    @Autowired
    private TicketUseCase tickets;
    @Autowired
    private ContractUseCase contracts;
    @Autowired
    private PaymentUseCase payments;
    @Autowired
    private ServicePlanUseCase plans;
    @Autowired
    private PaymentMethodUseCase methods;
    @Autowired
    private DashboardUseCase dashboard;

    @BeforeEach
    void stubUseCases() {
        when(authentication.login(any(), any())).thenReturn(new OpenedSession(new IssuedToken("token"), "secret", Duration.ofMinutes(30)));
        when(authentication.restore("secret")).thenReturn(new IssuedToken("token"));
        when(staff.list(any())).thenReturn(empty());
        when(staff.listCashiers(any())).thenReturn(empty());
        when(profiles.current()).thenReturn(new ProfileView(ID, "operator1", "a@example.org", Role.ADMIN, 0, 0, 0, 0, 0));
        when(profiles.menu(any())).thenReturn(empty());
        when(customers.search(any())).thenReturn(empty());
        when(customers.findByIdentification(any())).thenReturn(CUSTOMER);
        when(registers.list(any())).thenReturn(empty());
        when(tickets.list(any(), any())).thenReturn(empty());
        when(contracts.list(any(), any())).thenReturn(empty());
        when(payments.list(any())).thenReturn(empty());
        when(plans.list(any())).thenReturn(empty());
        when(methods.list(any())).thenReturn(empty());
        when(dashboard.metrics(any())).thenReturn(new DashboardMetricsView(0, 0, 0, 0, 0, 0, 0));
        when(dashboard.activity(any(), any(), any())).thenReturn(empty());
    }

    private static <T> PageResult<T> empty() {
        return new PageResult<>(List.of(), 0, 10, 0);
    }

    Stream<Example> operations() throws Exception {
        try (var stream = getClass().getResourceAsStream("/static/openapi.yaml")) {
            var paths = YAMLMapper.builder().build().readTree(stream).get("paths");
            return paths.properties().stream().flatMap(path -> path.getValue().properties().stream()
                .filter(method -> method.getValue().has("operationId"))
                .map(method -> new Example(path.getKey(), method.getKey(), method.getValue())));
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("operations")
    void documentedExampleReachesItsHandler(Example example) throws Exception {
        var response = mvc.perform(requestOf(example).with(jwt())).andReturn().getResponse();
        int expected = example.operation().get("responses").propertyNames().stream().filter(code -> code.startsWith("2"))
            .mapToInt(Integer::parseInt).findFirst().orElseThrow();
        assertThat(response.getStatus()).as("%s %s", example, response.getContentAsString()).isEqualTo(expected);
        String correlation = response.getHeader("X-Request-Id");
        assertThat(correlation).isNotBlank();
        if (expected == 204) {
            assertThat(response.getContentAsByteArray()).isEmpty();
        } else {
            var result = json.readTree(response.getContentAsByteArray());
            assertThat(result.at("/meta/requestId").asString()).isEqualTo(correlation);
            assertThat(result.has("data")).isTrue();
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("operations")
    void onlyPublicOperationsAcceptAnonymousRequests(Example example) throws Exception {
        var response = mvc.perform(requestOf(example)).andReturn().getResponse();
        if ((PublicEndpoints.OPERATIONS.contains(example.path()) || PublicEndpoints.SESSION.equals(example.path())) && "post".equals(example.method())) {
            assertThat(response.getStatus()).isLessThan(300);
            assertThat(example.operation().path("security").isArray()).as("documents its own security").isTrue();
        } else {
            assertThat(response.getStatus()).isEqualTo(401);
            assertThat(response.getHeader("WWW-Authenticate")).isEqualTo("Bearer");
            assertThat(response.getContentType()).startsWith("application/json");
            assertThat(json.readTree(response.getContentAsByteArray()).propertyNames()).containsExactlyInAnyOrder("meta", "error");
        }
    }

    @Test
    void sessionSecretTravelsOnlyInAProtectedCookie() throws Exception {
        var login = mvc.perform(post("/api/v1/auth/login").contentType("application/json")
            .content("{\"username\":\"operator1\",\"password\":\"Sample123\"}")).andReturn().getResponse();
        assertThat(login.getContentAsString()).doesNotContain("secret");
        assertThat(login.getHeader("Set-Cookie")).contains("session=secret", "HttpOnly", "SameSite=Strict",
            "Path=/api/v1/auth/refresh", "Max-Age=1800");
        var logout = mvc.perform(post("/api/v1/auth/logout").with(jwt())).andReturn().getResponse();
        assertThat(logout.getHeader("Set-Cookie")).contains("session=;", "Max-Age=0", "Path=/api/v1/auth/refresh");
    }

    @Test
    void sessionIsNotRestoredWithoutItsCookie() throws Exception {
        assertThat(mvc.perform(post("/api/v1/auth/refresh").with(jwt())).andReturn().getResponse().getStatus()).isEqualTo(401);
    }

    private MockHttpServletRequestBuilder requestOf(Example example) {
        var operation = example.operation();
        var builder = request(HttpMethod.valueOf(example.method().toUpperCase(Locale.ROOT)),
            example.path().replaceAll("\\{[a-zA-Z]+}", ID.toString()));
        operation.path("parameters").valueStream()
            .filter(parameter -> parameter.path("required").asBoolean(false) && "query".equals(parameter.path("in").asString("")))
            .forEach(parameter -> builder.queryParam(parameter.get("name").asString(), parameter.get("example").asString()));
        if (operation.path("security").path(0).has("sessionCookie")) builder.cookie(new Cookie("session", "secret"));
        var body = operation.at("/requestBody/content/application~1json/example");
        return body.isMissingNode() ? builder : builder.contentType("application/json").content(json.writeValueAsBytes(body));
    }

    record Example(String path, String method, JsonNode operation) {
        @Override
        public String toString() {
            return method + " " + path;
        }
    }
}
