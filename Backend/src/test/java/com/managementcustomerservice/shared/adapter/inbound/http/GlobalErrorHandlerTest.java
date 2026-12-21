package com.managementcustomerservice.shared.adapter.inbound.http;

import com.managementcustomerservice.shared.domain.CommonError;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpStatus;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class GlobalErrorHandlerTest {
    @ParameterizedTest
    @ValueSource(ints = {400, 500})
    void mapsFailuresWithoutExposingInput(int code, CapturedOutput output) throws Exception {
        String secret = "sensitive-marker-782";
        var request = new MockHttpServletRequest("GET", "/" + secret);
        request.setQueryString("token=" + secret);
        request.addHeader("X-Request-Id", secret);
        var response = new MockHttpServletResponse();
        var mapper = JsonMapper.builder().build();
        var handler = new GlobalErrorHandler(mapper);
        var status = HttpStatus.valueOf(code);
        var failure = code == 400 ? new ResponseStatusException(status, secret) : new IllegalStateException(secret);

        new RequestLogFilter().doFilter(request, response, (req, res) -> {
            var result = handler.handle(failure);
            response.setStatus(result.getStatusCode().value());
            mapper.writeValue(response.getOutputStream(), result.getBody());
        });

        var body = response.getContentAsString();
        String id = response.getHeader("X-Request-Id");
        assertThat(response.getStatus()).isEqualTo(code);
        assertThat(id).isNotBlank();
        assertThat(body).doesNotContain(secret);
        var result = mapper.readValue(body, Responses.Failure.class);
        assertThat(result.meta().requestId()).isEqualTo(id);
        assertThat(result.meta().timestamp()).isNotNull();
        assertThat(result.error().code()).isEqualTo(code == 400 ? "VALIDATION_FAILED" : "INTERNAL_SERVER_ERROR");
        assertThat(result.error().message()).isEqualTo(code == 400 ? CommonError.VALIDATION_FAILED.message() : CommonError.INTERNAL_SERVER_ERROR.message());
        assertThat(result.error().details()).isNullOrEmpty();
        assertThat(output.getAll()).contains(id, "status=" + code).doesNotContain(secret);
    }

    @Test
    void clientMistakesNeverBecomeServerErrors() {
        var handler = new GlobalErrorHandler(JsonMapper.builder().build());
        assertThat(handler.handle(new HttpMessageNotReadableException("malformed",
            new MockHttpInputMessage(new byte[0]))).getStatusCode().value()).isEqualTo(400);
        assertThat(handler.handle(new TypeMismatchException("abc", Long.class)).getStatusCode().value()).isEqualTo(400);
        var method = handler.handle(new HttpRequestMethodNotSupportedException("TRACE"));
        assertThat(method.getStatusCode().value()).isEqualTo(405);
        assertThat(method.getBody().error().code()).isEqualTo(CommonError.METHOD_NOT_ALLOWED.name());
    }
}
