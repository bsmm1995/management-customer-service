package com.managementcustomerservice.shared.infrastructure.adapter.in.rest;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@WebMvcTest(properties = "app.request-limits.attempts=3")
@Import(RestTestApplication.class)
@MockitoBean(types = {PasswordRecoveryUseCase.class, StaffManagementUseCase.class, ProfileUseCase.class,
    CustomerRegistrationUseCase.class, CustomerManagementUseCase.class, CashRegisterUseCase.class, TicketUseCase.class,
    PaymentUseCase.class, ServicePlanUseCase.class, PaymentMethodUseCase.class, DashboardUseCase.class, JwtDecoder.class})
class ProblemResponsesTest {
    private static final String LOGIN = "/api/v1/auth/login";
    private static final String CONTRACT = "/api/v1/contracts/1";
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
            .andExpect(content().contentType("application/problem+json"))
            .andExpect(jsonPath("$.type").value("urn:problem:customer-service:validation-failed"))
            .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
            .andExpect(jsonPath("$.errors[*].field").value(hasItem("username")))
            .andExpect(content().string(not(containsString("script"))));
        verifyNoInteractions(authentication);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{", "[]", "{\"username\":\"operator1\",\"password\":\"Sample123\",\"role\":\"ADMIN\"}"})
    void malformedOrUnknownContentIsRejected(String body) throws Exception {
        mvc.perform(login("10.0.0." + body.length(), body)).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void repeatedAttemptsFromOneClientAreLimited() throws Exception {
        when(authentication.login(any(), any())).thenThrow(new BusinessException(IdentityError.INVALID_CREDENTIALS));
        String body = "{\"username\":\"operator1\",\"password\":\"Sample123\"}";
        for (int i = 0; i < 3; i++) mvc.perform(login("10.0.1.1", body)).andExpect(status().isUnauthorized());
        mvc.perform(login("10.0.1.1", body)).andExpect(status().isTooManyRequests())
            .andExpect(header().exists("Retry-After")).andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"));
        mvc.perform(login("10.0.1.2", body)).andExpect(status().isUnauthorized());
    }

    @Test
    void oversizedBodyIsRejectedBeforeAuthentication() throws Exception {
        mvc.perform(login("10.0.2.1", "x".repeat(65_537))).andExpect(status().is(413))
            .andExpect(jsonPath("$.code").value("PAYLOAD_TOO_LARGE"));
    }

    @Test
    void transportFailuresKeepTheProblemFormat() throws Exception {
        mvc.perform(put(CONTRACT).with(jwt())).andExpect(status().isMethodNotAllowed())
            .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
        mvc.perform(post(LOGIN).contentType("text/plain").content("x")).andExpect(status().isUnsupportedMediaType());
        mvc.perform(get("/api/v1/unknown").with(jwt())).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        mvc.perform(delete("/api/v1/contracts/abc").with(jwt())).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/contracts?size=101").with(jwt())).andExpect(status().isBadRequest());
    }

    @Test
    void databaseConflictsAndFailuresHideTheirCause() throws Exception {
        doThrow(new DataIntegrityViolationException("secret constraint")).doThrow(new IllegalStateException("secret state"))
            .when(contracts).archive(1);
        mvc.perform(delete(CONTRACT).with(jwt())).andExpect(status().isConflict())
            .andExpect(content().string(not(containsString("secret"))));
        mvc.perform(delete(CONTRACT).with(jwt())).andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.code").value("INTERNAL_SERVER_ERROR"))
            .andExpect(content().string(not(containsString("secret"))));
    }

    @ParameterizedTest
    @EnumSource(BillingError.class)
    void businessFailuresFollowTheirKind(BillingError error) throws Exception {
        doThrow(new BusinessException(error)).when(contracts).archive(1);
        mvc.perform(delete(CONTRACT).with(jwt()))
            .andExpect(status().is(error == BillingError.INVALID_END_DATE ? 422 : 409))
            .andExpect(jsonPath("$.code").value(error.name())).andExpect(jsonPath("$.detail").value(error.message()));
    }
}
