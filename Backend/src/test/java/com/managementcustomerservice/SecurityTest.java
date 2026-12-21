package com.managementcustomerservice;

import com.managementcustomerservice.shared.adapter.inbound.http.GlobalErrorHandler;
import com.managementcustomerservice.identity.adapter.inbound.http.IdentityController;
import com.managementcustomerservice.identity.application.Accounts;
import com.managementcustomerservice.identity.application.Recovery;
import com.managementcustomerservice.shared.domain.CommonError;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SecurityTest {
    private final GlobalErrorHandler errors = new GlobalErrorHandler(JsonMapper.builder().build());

    @Test
    void challengesAnonymousClients() throws Exception {
        var response = new MockHttpServletResponse();
        errors.reject(response, CommonError.UNAUTHORIZED);
        assertThat(response.getHeader("WWW-Authenticate")).isEqualTo("Bearer");
        assertThat(response.getContentAsString()).contains("UNAUTHORIZED");
    }

    @Test
    void invalidLoginNeverReachesAccountService() throws Exception {
        var accounts = mock(Accounts.class);
        var mvc = MockMvcBuilders.standaloneSetup(new IdentityController(accounts, mock(Recovery.class)))
                .setControllerAdvice(errors).build();
        mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content("{\"username\":\"!\",\"password\":\"short\"}")).andExpect(status().isBadRequest());
        verifyNoInteractions(accounts);
    }
}
