package com.managementcustomerservice.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import com.managementcustomerservice.ManagementCustomerServiceApplication;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.time.LocalDate;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Exercises the running application by role and compares every response with the contract. */
@Tag("postgres")
@SpringBootTest(classes = ManagementCustomerServiceApplication.class)
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CustomerServiceFlowIntegrationTest {
    private static final String PASSWORD = "Sample12345678";
    private static final String SUFFIX = Long.toString(System.currentTimeMillis() % 1_000_000_000L);
    private static final String END_DATE = LocalDate.now().plusYears(1).toString();
    private final Map<String, String> tokens = new HashMap<>();
    private final JsonMapper json = JsonMapper.builder().build();
    private JsonNode contract;
    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private JavaMailSender mail;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        PostgresTestDatabase.applicationProperties().forEach((name, value) -> registry.add(name, () -> value));
        registry.add("app.identity.jwt-key", () -> Base64.getEncoder().encodeToString(new byte[32]));
        registry.add("app.identity.administrator.password", () -> PASSWORD);
        registry.add("app.identity.administrator.email", () -> "admin@example.org");
        registry.add("app.request-limits.attempts", () -> 1000);
    }

    @BeforeAll
    void readContract() throws Exception {
        try (var stream = getClass().getResourceAsStream("/static/openapi.yaml")) {
            contract = YAMLMapper.builder().build().readTree(stream);
        }
        login("operator1");
    }

    private void login(String username) throws Exception {
        tokens.put(username, call(null, "POST", "/auth/login", 200,
            Map.of("username", username, "password", PASSWORD)).get("token").asString());
    }

    private JsonNode call(String user, String method, String path, int status, Object body) throws Exception {
        var builder = request(HttpMethod.valueOf(method), "/api/v1" + path);
        if (user != null) builder.header("Authorization", "Bearer " + tokens.get(user));
        if (body != null) builder.contentType("application/json").content(json.writeValueAsBytes(body));
        var response = mvc.perform(builder).andReturn().getResponse();
        String content = response.getContentAsString();
        assertThat(response.getStatus()).as("%s %s %s", method, path, content).isEqualTo(status);
        if (content.isEmpty()) return null;
        var result = json.readTree(content);
        if (status >= 400) return result.at("/error/code");
        matchesContract(method, path, status, result.get("data"));
        return result.get("data");
    }

    private JsonNode operation(String method, String path) {
        String route = path.replaceAll("[?].*", "");
        return contract.get("paths").properties().stream()
            .filter(p -> ("/api/v1" + route).matches(p.getKey().replaceAll("[{][a-zA-Z]+}", "[0-9a-f-]{36}")))
            .map(p -> p.getValue().path(method.toLowerCase(Locale.ROOT))).filter(o -> !o.isMissingNode()).findFirst().orElseThrow();
    }

    private void matchesContract(String method, String path, int status, JsonNode data) {
        var operation = operation(method, path);
        var schema = resolve(resolve(operation.at("/responses/" + status + "/content/application~1json/schema")).at("/properties/data"));
        for (JsonNode row : data.isArray() ? data : json.createArrayNode().add(data)) {
            var item = data.isArray() ? resolve(schema.get("items")) : schema;
            var names = row.propertyStream().map(Map.Entry::getKey).collect(Collectors.toSet());
            assertThat(item.get("properties").propertyNames()).as(path).containsAll(names);
            assertThat(names).as(path).containsAll(item.get("required").valueStream().map(JsonNode::asString).toList());
        }
    }

    private JsonNode resolve(JsonNode node) {
        return node.has("$ref") ? contract.at(node.get("$ref").asString().substring(1)) : node;
    }

    private UUID create(String user, String path, Object body) throws Exception {
        return UUID.fromString(call(user, "POST", path, 201, body).get("id").asString());
    }

    private void change(String user, String method, String path, Object body) throws Exception {
        call(user, method, path, 204, body);
    }

    private void rejected(String user, String method, String path, int status, String code, Object body) throws Exception {
        assertThat(call(user, method, path, status, body).asString()).isEqualTo(code);
        assertThat(operation(method, path).get("responses").has(String.valueOf(status))).as(method + " " + path).isTrue();
    }

    private String staff(String role, String prefix) throws Exception {
        String username = prefix + SUFFIX;
        create("operator1", "/users", Map.of("username", username, "email", username + "@example.org",
            "role", role, "password", PASSWORD));
        login(username);
        return username;
    }

    private UUID id(String user) throws Exception {
        return UUID.fromString(call(user, "GET", "/profile", 200, null).get("id").asString());
    }

    private Map<String, Object> plan(String name) {
        return Map.of("name", name, "description", "Residential", "equipment", "Router", "speedMbps", 100, "price", 19.99);
    }

    private UUID customer(String cashier, String prefix) throws Exception {
        return create(cashier, "/customers", Map.of("firstName", "Ana", "lastName", "Mora", "identification",
            (prefix + SUFFIX + "0000000000").substring(0, 10), "email", "ana" + SUFFIX + "@example.org", "phone", "0991234567",
            "address", "Sample street and number 10", "addressReference", "Next to the sample park"));
    }

    @Test
    void catalogsAndRegistersSupportTheirWholeLifecycle() throws Exception {
        UUID plan = create("operator1", "/services", plan("Plan " + SUFFIX));
        rejected("operator1", "POST", "/services", 409, "CONFLICT", plan("plan " + SUFFIX));
        change("operator1", "PUT", "/services/" + plan, plan("Plan B " + SUFFIX));
        assertThat(call("operator1", "GET", "/services?search=Plan B " + SUFFIX, 200, null)).hasSize(1);
        change("operator1", "DELETE", "/services/" + plan, null);
        rejected("operator1", "DELETE", "/services/" + plan, 404, "RESOURCE_NOT_FOUND", null);
        create("operator1", "/services", plan("Plan B " + SUFFIX));
        UUID method = create("operator1", "/payment-methods", Map.of("name", "Method " + SUFFIX));
        change("operator1", "PUT", "/payment-methods/" + method, Map.of("name", "Method B " + SUFFIX));
        change("operator1", "DELETE", "/payment-methods/" + method, null);
        UUID register = create("operator1", "/registers", Map.of("name", "R" + SUFFIX));
        change("operator1", "PUT", "/registers/" + register, Map.of("name", "RB" + SUFFIX));
        change("operator1", "DELETE", "/registers/" + register, null);
        String cashier = staff("CASHIER", "catalog");
        rejected(cashier, "POST", "/services", 403, "ACCESS_DENIED", plan("Denied " + SUFFIX));
        rejected("operator1", "POST", "/services", 400, "VALIDATION_FAILED", Map.of("name", " "));
        rejected(null, "GET", "/services", 401, "UNAUTHORIZED", null);
    }

    @Test
    void managerRequestKeepsItsApproval() throws Exception {
        String manager = staff("MANAGER", "approver");
        String username = "pending" + SUFFIX;
        UUID pending = create(manager, "/users", Map.of("username", username, "email", username + "@example.org",
            "role", "CASHIER", "password", PASSWORD));
        assertThat(call(manager, "GET", "/users", 200, null)).hasSize(1);
        rejected(null, "POST", "/auth/login", 401, "INVALID_CREDENTIALS", Map.of("username", username, "password", PASSWORD));
        rejected(manager, "PATCH", "/users/" + pending + "/approval", 403, "ACCESS_DENIED", null);
        change("operator1", "PATCH", "/users/" + pending + "/approval", null);
        var approved = call("operator1", "GET", "/users?search=" + username, 200, null).get(0);
        assertThat(approved.get("approvedBy").asString()).isEqualTo("operator1");
        assertThat(approved.get("approvedAt").asString()).isNotBlank();
        login(username);
        change("operator1", "PUT", "/users/" + pending, Map.of("username", username, "email", username + "@example.org",
            "role", "CASHIER", "status", "BLOCKED"));
        rejected(username, "GET", "/profile", 401, "UNAUTHORIZED", null);
        change("operator1", "DELETE", "/users/" + pending, null);
    }

    @Test
    void fifthWrongPasswordLocksTheAccount() throws Exception {
        String cashier = staff("CASHIER", "locked");
        for (int i = 0; i < 5; i++)
            rejected(null, "POST", "/auth/login", 401, "INVALID_CREDENTIALS", Map.of("username", cashier, "password", "Wrong1234"));
        rejected(null, "POST", "/auth/login", 401, "INVALID_CREDENTIALS", Map.of("username", cashier, "password", PASSWORD));
    }

    @Test
    void counterServesTheWholeContractLifecycle() throws Exception {
        String manager = staff("MANAGER", "manager");
        String cashier = staff("CASHIER", "cashier");
        String other = staff("CASHIER", "another");
        UUID cashierId = id(cashier);
        UUID register = create("operator1", "/registers", Map.of("name", "C" + SUFFIX));
        change(manager, "PUT", "/registers/" + register + "/assignments", Map.of("cashierId", cashierId));
        change(manager, "PUT", "/registers/" + register + "/assignments", Map.of("cashierId", id(other)));
        rejected(manager, "PUT", "/registers/" + register + "/assignments", 409, "CASH_REGISTER_CAPACITY_EXCEEDED",
            Map.of("cashierId", id(staff("CASHIER", "thirdone"))));
        change(cashier, "POST", "/registers/" + register + "/session", null);
        rejected(other, "POST", "/registers/" + register + "/session", 409, "CASH_REGISTER_ALREADY_IN_USE", null);
        rejected("operator1", "DELETE", "/registers/" + register, 409, "CASH_REGISTER_ALREADY_IN_USE", null);
        UUID customer = customer(cashier, "1");
        rejected(cashier, "POST", "/tickets", 409, "CONTRACT_REQUIRED", Map.of("customerId", customer, "type", "PAYMENT"));
        UUID plan = create("operator1", "/services", plan("Flow " + SUFFIX));
        UUID nextPlan = create("operator1", "/services", plan("Flow next " + SUFFIX));
        UUID method = create("operator1", "/payment-methods", Map.of("name", "Flow " + SUFFIX));

        UUID ticket = attend(manager, cashier, register, cashierId, customer, "SUBSCRIPTION");
        assertThat(registerSession(cashier)).isEqualTo("CURRENT");
        assertThat(registerSession(other)).isEqualTo("OCCUPIED");
        login(cashier);
        assertThat(registerSession(cashier)).isEqualTo("PREVIOUS");
        change(cashier, "POST", "/registers/" + register + "/session", null);
        rejected(cashier, "POST", "/contracts", 422, "INVALID_END_DATE", Map.of("ticketId", ticket, "customerId", customer,
            "serviceId", plan, "methodId", method, "endDate", LocalDate.now().minusDays(2).toString()));
        UUID first = create(cashier, "/contracts", Map.of("ticketId", ticket, "customerId", customer, "serviceId", plan,
            "methodId", method, "endDate", END_DATE));
        rejected("operator1", "DELETE", "/services/" + plan, 409, "CATALOG_IN_USE", null);

        ticket = attend(manager, cashier, register, cashierId, customer, "PAYMENT");
        rejected(cashier, "DELETE", "/registers/" + register + "/session", 409, "SERVICE_IN_PROGRESS", null);
        rejected(cashier, "POST", "/payments", 422, "AMOUNT_MISMATCH", Map.of("contractId", first, "ticketId", ticket, "amount", 5));
        var dearer = new HashMap<>(plan("Flow " + SUFFIX));
        dearer.put("price", 25);
        change("operator1", "PUT", "/services/" + plan, dearer);
        assertThat(call(cashier, "GET", "/contracts?customerId=" + customer, 200, null).get(0).get("monthlyPrice").asDouble())
            .isEqualTo(19.99);
        UUID payment = create(cashier, "/payments", Map.of("contractId", first, "ticketId", ticket, "amount", 19.99));
        rejected(cashier, "POST", "/payments", 409, "TICKET_MISMATCH", Map.of("contractId", first, "ticketId", ticket, "amount", 19.99));
        long number = call(cashier, "GET", "/contracts?customerId=" + customer, 200, null).get(0).get("number").asLong();
        assertThat(call(cashier, "GET", "/contracts?search=" + number, 200, null)).hasSize(1);
        assertThat(call(cashier, "GET", "/payments?search=" + number, 200, null)).hasSize(1);
        rejected(cashier, "DELETE", "/payments/" + payment, 403, "ACCESS_DENIED", null);
        change("operator1", "DELETE", "/payments/" + payment, null);

        ticket = attend(manager, cashier, register, cashierId, customer, "CHANGE_PLAN");
        UUID second = UUID.fromString(call(cashier, "PATCH", "/contracts/" + first + "/plan", 200,
            Map.of("ticketId", ticket, "serviceId", nextPlan)).get("id").asString());
        assertThat(statuses(cashier, customer)).containsExactly("RENEWED", "REPLACED");
        UUID card = create("operator1", "/payment-methods", Map.of("name", "Flow card " + SUFFIX));
        ticket = attend(manager, cashier, register, cashierId, customer, "CHANGE_METHOD");
        change(cashier, "PATCH", "/contracts/" + second + "/method", Map.of("ticketId", ticket, "methodId", card));
        rejected(cashier, "DELETE", "/customers/" + customer, 409, "ACTIVE_CONTRACT", null);
        rejected("operator1", "DELETE", "/contracts/" + second, 409, "ACTIVE_CONTRACT", null);
        ticket = attend(manager, cashier, register, cashierId, customer, "CANCELLATION");
        change(cashier, "POST", "/contracts/" + second + "/cancellation", Map.of("ticketId", ticket));
        change("operator1", "DELETE", "/contracts/" + second, null);
        assertThat(statuses(cashier, customer)).containsExactly("REPLACED");

        for (String group : new String[] {"REGISTER", "CASHIER", "MANAGER"}) {
            var busiest = call("operator1", "GET", "/dashboard/activity?size=100&group=" + group, 200, null);
            assertThat(busiest.valueStream().filter(row -> row.get("name").asString().endsWith(SUFFIX))
                .mapToLong(row -> row.get("attended").asLong()).max()).hasValue(5);
        }
        rejected("operator1", "GET", "/dashboard?from=2030-02-01&to=2030-01-01", 400, "INVALID_RANGE", null);
        assertThat(call("operator1", "GET", "/dashboard", 200, null).get("attended").asLong()).isGreaterThanOrEqualTo(5);
        change(cashier, "DELETE", "/registers/" + register + "/session", null);
        change("operator1", "DELETE", "/registers/" + register, null);
        change(cashier, "DELETE", "/customers/" + customer, null);
    }

    private UUID attend(String manager, String cashier, UUID register, UUID cashierId, UUID customer, String type) throws Exception {
        UUID ticket = create(cashier, "/tickets", Map.of("customerId", customer, "type", type));
        change(manager, "PUT", "/tickets/" + ticket + "/assignment", Map.of("registerId", register, "cashierId", cashierId));
        change(cashier, "PATCH", "/tickets/" + ticket + "/start", null);
        assertThat(call(cashier, "GET", "/tickets?status=IN_PROGRESS", 200, null)).hasSize(1);
        return ticket;
    }

    private String registerSession(String user) throws Exception {
        return call(user, "GET", "/registers?search=C" + SUFFIX, 200, null).get(0).get("session").asString();
    }

    private Iterable<String> statuses(String user, UUID customer) throws Exception {
        return call(user, "GET", "/contracts?customerId=" + customer, 200, null).valueStream()
            .map(row -> row.get("status").asString()).toList();
    }

    @Test
    void menusFollowTheirConfiguredOrder() throws Exception {
        assertThat(call("operator1", "GET", "/menu", 200, null).get(0).get("path").asString()).isEqualTo("dashboard");
        String cashier = staff("CASHIER", "menuuser");
        assertThat(call(cashier, "GET", "/menu", 200, null).valueStream().map(row -> row.get("path").asString()))
            .startsWith("registers", "tickets", "customers");
    }

    private Map<String, Object> registration(String username) {
        return Map.of("firstName", "Eva", "lastName", "Paz", "identification", ("2" + SUFFIX + "0000000000").substring(0, 10),
            "email", username + "@example.org", "phone", "0991234567", "address", "Sample street and number 10",
            "addressReference", "Next to the sample park", "username", username, "password", PASSWORD);
    }

    @Test
    void registrationSignsInAndSeesOnlyItsOwnTicket() throws Exception {
        String username = "client" + SUFFIX;
        create(null, "/registration", registration(username));
        login(username);
        var own = call(username, "GET", "/tickets", 200, null);
        assertThat(own).hasSize(1);
        assertThat(own.get(0).get("type").asString()).isEqualTo("SUBSCRIPTION");
        assertThat(call(username, "GET", "/profile", 200, null).get("waiting").asLong()).isOne();
        rejected(username, "GET", "/customers", 403, "ACCESS_DENIED", null);
        rejected(null, "POST", "/registration", 409, "CONFLICT", registration(username));
    }

    @Test
    void customerEmailAndRecoveryAddressChangeTogether() throws Exception {
        String username = "moved" + SUFFIX;
        var details = new HashMap<>(registration(username));
        details.put("identification", ("5" + SUFFIX + "0000000000").substring(0, 10));
        UUID customer = create(null, "/registration", details);
        String cashier = staff("CASHIER", "editor");
        details.keySet().removeAll(List.of("username", "password"));
        details.put("email", "new" + username + "@example.org");
        change(cashier, "PUT", "/customers/" + customer, details);
        login(username);
        assertThat(call(username, "GET", "/profile", 200, null).get("email").asString()).isEqualTo("new" + username + "@example.org");
    }

    @Test
    void impossibleDatesAreNotReportedAsAConflict() throws Exception {
        rejected("operator1", "GET", "/dashboard?from=2030-01-01&to=%2B999999-12-31", 400, "VALIDATION_FAILED", null);
    }

    @Test
    void resetLinkWorksOnceAndEndsOpenSessions() throws Exception {
        String cashier = staff("CASHIER", "forgot");
        change(null, "POST", "/auth/forgot", Map.of("email", cashier + "@example.org"));
        var message = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail, timeout(5000)).send(message.capture());
        var link = Pattern.compile("/reset#([0-9a-f]{64})").matcher(message.getValue().getText());
        assertThat(link.find()).isTrue();
        var body = Map.of("token", link.group(1), "password", "Changed1234");
        change(null, "POST", "/auth/reset", body);
        rejected(cashier, "GET", "/profile", 401, "UNAUTHORIZED", null);
        rejected(null, "POST", "/auth/reset", 400, "INVALID_RESET_TOKEN", body);
        call(null, "POST", "/auth/login", 200, Map.of("username", cashier, "password", "Changed1234"));
    }

    @Test
    void reloadingThePageKeepsTheSessionUntilItIsRevoked() throws Exception {
        String cashier = staff("CASHIER", "reloads");
        var credentials = json.writeValueAsBytes(Map.of("username", cashier, "password", PASSWORD));
        var cookie = mvc.perform(request(HttpMethod.POST, "/api/v1/auth/login").contentType("application/json")
            .content(credentials)).andReturn().getResponse().getCookie("session");
        for (int reload = 0; reload < 2; reload++) {
            var restored = restore(cookie);
            assertThat(restored.getStatus()).isEqualTo(200);
            tokens.put(cashier, json.readTree(restored.getContentAsByteArray()).at("/data/token").asString());
            assertThat(call(cashier, "GET", "/profile", 200, null).get("username").asString()).isEqualTo(cashier);
        }
        change(cashier, "POST", "/auth/logout", null);
        assertThat(restore(cookie).getStatus()).isEqualTo(401);
    }

    private MockHttpServletResponse restore(Cookie cookie) throws Exception {
        return mvc.perform(request(HttpMethod.POST, "/api/v1/auth/refresh").cookie(cookie)).andReturn().getResponse();
    }

    @Test
    void monitoringIsPublicAndSchemaHistoryIsForAdministrators() throws Exception {
        String cashier = staff("CASHIER", "metrics");
        assertThat(actuator(null, "health").getStatus()).isEqualTo(200);
        assertThat(actuator(null, "health").getContentAsString()).doesNotContain("components");
        for (String endpoint : List.of("info", "metrics", "metrics/jvm.memory.used", "prometheus")) {
            assertThat(actuator(null, endpoint).getStatus()).as(endpoint).isEqualTo(200);
        }
        assertThat(actuator(null, "liquibase").getStatus()).isEqualTo(401);
        assertThat(actuator(cashier, "liquibase").getStatus()).isEqualTo(403);
        assertThat(actuator("operator1", "liquibase").getContentAsString()).contains("001-schema");
    }

    private MockHttpServletResponse actuator(String user, String endpoint) throws Exception {
        var builder = request(HttpMethod.GET, "/actuator/" + endpoint);
        if (user != null) builder.header("Authorization", "Bearer " + tokens.get(user));
        return mvc.perform(builder).andReturn().getResponse();
    }

    @Test
    void auditTrailRecordsTheActorOfEachRequest() throws Exception {
        String cashier = staff("CASHIER", "auditor");
        UUID customer = customer(cashier, "3");
        try (var connection = PostgresTestDatabase.connect();
             var statement = connection.prepareStatement("select created_by,host(created_ip) from customers where id=?")) {
            statement.setObject(1, customer);
            try (var row = statement.executeQuery()) {
                assertThat(row.next()).isTrue();
                assertThat(row.getObject(1, UUID.class)).isEqualTo(id(cashier));
                assertThat(row.getString(2)).isEqualTo("127.0.0.1");
            }
        }
    }
}
