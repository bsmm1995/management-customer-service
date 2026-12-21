package com.managementcustomerservice.adapter.inbound.http;

import java.time.Duration;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class GlobalErrorHandlerTest {
    @ParameterizedTest
    @ValueSource(ints = {400, 500})
    void mapsFailuresWithoutExposingInput(int code, CapturedOutput output) {
        String secret = "sensitive-marker-782";
        var request = MockServerHttpRequest.get("/" + secret + "?token=" + secret)
                .header("X-Request-Id", secret).build();
        var exchange = MockServerWebExchange.from(request);
        var mapper = JsonMapper.builder().build();
        var handler = new GlobalErrorHandler(mapper);
        var status = HttpStatus.valueOf(code);
        var failure = code == 400 ? new ResponseStatusException(status, secret) : new IllegalStateException(secret);

        new RequestLogFilter().filter(exchange, current -> handler.handle(current, failure))
                .block(Duration.ofSeconds(3));

        var response = exchange.getResponse();
        var body = response.getBodyAsString().block(Duration.ofSeconds(3));
        String id = response.getHeaders().getFirst("X-Request-Id");
        assertThat(response.getStatusCode()).isEqualTo(status);
        assertThat(id).isNotBlank();
        assertThat(body).doesNotContain(secret);
        assertThat(mapper.readValue(body, ErrorDto.class))
                .isEqualTo(new ErrorDto(code, status.name(), status.getReasonPhrase(), id));
        assertThat(output.getAll()).contains(id, "status=" + code).doesNotContain(secret);
    }
}
