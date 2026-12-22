package com.managementcustomerservice.shared.infrastructure.adapter.in.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.managementcustomerservice.billing.application.port.in.ContractUseCase;
import com.managementcustomerservice.billing.application.port.in.PaymentMethodUseCase;
import com.managementcustomerservice.billing.application.port.in.PaymentUseCase;
import com.managementcustomerservice.billing.application.port.in.ServicePlanUseCase;
import com.managementcustomerservice.billing.domain.exception.BillingError;
import com.managementcustomerservice.customer.application.port.in.CustomerManagementUseCase;
import com.managementcustomerservice.customer.application.port.in.CustomerRegistrationUseCase;
import com.managementcustomerservice.identity.application.port.in.AuthenticationUseCase;
import com.managementcustomerservice.identity.application.port.in.PasswordRecoveryUseCase;
import com.managementcustomerservice.identity.application.port.in.ProfileUseCase;
import com.managementcustomerservice.identity.application.port.in.StaffManagementUseCase;
import com.managementcustomerservice.identity.domain.exception.IdentityError;
import com.managementcustomerservice.queue.application.port.in.CashRegisterUseCase;
import com.managementcustomerservice.queue.application.port.in.TicketUseCase;
import com.managementcustomerservice.reporting.application.port.in.DashboardUseCase;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.ErrorKind;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.sql.SQLException;
import java.util.UUID;

@ExtendWith(OutputCaptureExtension.class)
@WebMvcTest(properties = "app.request-limits.attempts=3")
@Import(RestTestApplication.class)
@MockitoBean(types = {PasswordRecoveryUseCase.class, StaffManagementUseCase.class, ProfileUseCase.class,
    CustomerRegistrationUseCase.class, CustomerManagementUseCase.class, CashRegisterUseCase.class, TicketUseCase.class,
    PaymentUseCase.class, ServicePlanUseCase.class, PaymentMethodUseCase.class, DashboardUseCase.class, JwtDecoder.class})
class ProblemResponsesTest {
    private static final UUID CONTRACT_ID = UUID.randomUUID();
    private static final String LOGIN = "/api/v1/auth/login";
    private static final String CONTRACT = "/api/v1/contracts/" + CONTRACT_ID;
    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private AuthenticationUseCase authentication;
    @MockitoBean
    private ContractUseCase contracts;

    private static MockHttpServletRequestBuilder login(String client, String body) {
        return post(LOGIN).contentType("application/json").content(body).with(request -> {
            request.setRemoteAddr(client);
            return request;
        });
    }

    @Test
    void invalidBodyListsItsFieldsWithoutEchoingValues() throws Exception {
        mvc.perform(login("10.0.0.1", "{\"username\":\"!\",\"password\":\"<script>\"}")).andExpect(status().isBadRequest())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.error.type").value("urn:problem:customer-service:validation-failed"))
            .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"))
            .andExpect(jsonPath("$.error.errors[*].field").value(hasItem("username")))
            .andExpect(content().string(not(containsString("script"))));
        verifyNoInteractions(authentication);
    }

    @Test
    void failureCarriesTheIdentifierOfItsHeaderAndLogLines(CapturedOutput output) throws Exception {
        var response = mvc.perform(login("10.0.3.1", "{}")).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.length()").value(2)).andExpect(jsonPath("$.error").value(not(hasKey("requestId"))))
            .andExpect(jsonPath("$.meta.timestamp").exists()).andReturn().getResponse();
        String id = response.getHeader("X-Request-Id");
        assertThat(JsonMapper.shared().readTree(response.getContentAsString()).at("/meta/requestId").asString()).isEqualTo(id);
        assertThat(output.getOut().lines().filter(line -> line.contains("requestId=" + id)))
            .anyMatch(line -> line.contains("route=" + LOGIN + " status=400 errorCode=VALIDATION_FAILED"));
    }

    @ParameterizedTest
    @CsvSource({"400,VALIDATION_FAILED", "404,RESOURCE_NOT_FOUND", "405,METHOD_NOT_ALLOWED", "500,INTERNAL_SERVER_ERROR",
        "503,SERVICE_UNAVAILABLE"})
    void containerFailuresUseTheSameEnvelope(int status, String code) throws Exception {
        mvc.perform(get("/error").requestAttr(RequestDispatcher.ERROR_STATUS_CODE, status)
            .requestAttr(RequestDispatcher.ERROR_REQUEST_URI, CONTRACT).with(request -> {
                request.setDispatcherType(DispatcherType.ERROR);
                return request;
            })).andExpect(status().is(status)).andExpect(jsonPath("$.meta.requestId").exists())
            .andExpect(jsonPath("$.error.code").value(code)).andExpect(jsonPath("$.error.instance").value(CONTRACT));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{", "[]", "{\"username\":\"operator1\",\"password\":\"Sample123\",\"role\":\"ADMIN\"}"})
    void malformedOrUnknownContentIsRejected(String body) throws Exception {
        mvc.perform(login("10.0.0." + body.length(), body)).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"));
    }

    @Test
    void repeatedAttemptsFromOneClientAreLimited() throws Exception {
        when(authentication.login(any(), any())).thenThrow(new BusinessException(IdentityError.INVALID_CREDENTIALS));
        String body = "{\"username\":\"operator1\",\"password\":\"Sample123\"}";
        for (int i = 0; i < 3; i++) mvc.perform(login("10.0.1.1", body)).andExpect(status().isUnauthorized());
        mvc.perform(login("10.0.1.1", body)).andExpect(status().isTooManyRequests())
            .andExpect(header().exists("Retry-After")).andExpect(jsonPath("$.error.code").value("TOO_MANY_REQUESTS"));
        mvc.perform(login("10.0.1.2", body)).andExpect(status().isUnauthorized());
    }

    @Test
    void oversizedBodyIsRejectedBeforeAuthentication() throws Exception {
        mvc.perform(login("10.0.2.1", "x".repeat(65_537))).andExpect(status().is(413))
            .andExpect(jsonPath("$.error.code").value("PAYLOAD_TOO_LARGE"));
    }

    @Test
    void transportFailuresKeepTheProblemFormat() throws Exception {
        mvc.perform(put(CONTRACT).with(jwt())).andExpect(status().isMethodNotAllowed())
            .andExpect(jsonPath("$.error.code").value("METHOD_NOT_ALLOWED"));
        mvc.perform(post(LOGIN).contentType("text/plain").content("x")).andExpect(status().isUnsupportedMediaType());
        mvc.perform(get("/api/v1/unknown").with(jwt())).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error.code").value("RESOURCE_NOT_FOUND"));
        mvc.perform(delete("/api/v1/contracts/abc").with(jwt())).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/contracts?size=101").with(jwt())).andExpect(status().isBadRequest());
    }

    @Test
    void databaseConflictsAndFailuresHideTheirCause() throws Exception {
        doThrow(violation("23505")).doThrow(violation("22021")).doThrow(violation("23514"))
            .doThrow(new IllegalStateException("secret state")).when(contracts).archive(CONTRACT_ID);
        for (int expected : new int[] {409, 400, 500}) {
            mvc.perform(delete(CONTRACT).with(jwt())).andExpect(status().is(expected))
                .andExpect(content().string(not(containsString("secret"))));
        }
        mvc.perform(delete(CONTRACT).with(jwt())).andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.error.code").value("INTERNAL_SERVER_ERROR"))
            .andExpect(content().string(not(containsString("secret"))));
    }

    @ParameterizedTest
    @EnumSource(BillingError.class)
    void businessFailuresFollowTheirKind(BillingError error) throws Exception {
        doThrow(new BusinessException(error)).when(contracts).archive(CONTRACT_ID);
        mvc.perform(delete(CONTRACT).with(jwt()))
            .andExpect(status().is(error.kind() == ErrorKind.UNPROCESSABLE ? 422 : 409))
            .andExpect(jsonPath("$.error.code").value(error.name())).andExpect(jsonPath("$.error.detail").value(error.message()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/v1/auth/%6Cogin", "/api/v1/%61uth/login"})
    void anotherSpellingOfTheAddressSharesTheLimit(String spelling) throws Exception {
        when(authentication.login(any(), any())).thenThrow(new BusinessException(IdentityError.INVALID_CREDENTIALS));
        String body = "{\"username\":\"operator1\",\"password\":\"Sample123\"}";
        String client = "10.0.4." + spelling.indexOf('%');
        for (int i = 0; i < 3; i++) mvc.perform(login(client, body)).andExpect(status().isUnauthorized());
        mvc.perform(post(URI.create(spelling)).contentType("application/json").content(body).with(request -> {
            request.setRemoteAddr(client);
            return request;
        })).andExpect(status().isTooManyRequests());
    }

    private static DataIntegrityViolationException violation(String state) {
        return new DataIntegrityViolationException("secret constraint", new SQLException("secret cause", state));
    }
}
