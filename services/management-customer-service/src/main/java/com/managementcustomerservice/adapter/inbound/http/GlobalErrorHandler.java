package com.managementcustomerservice.adapter.inbound.http;

import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.ErrorResponse;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

@Component
@Order(-2)
public final class GlobalErrorHandler implements WebExceptionHandler {
    private final JsonMapper mapper;

    public GlobalErrorHandler(JsonMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable failure) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(failure);
        }
        if (failure instanceof ErrorResponse error) {
            var status = HttpStatus.resolve(error.getStatusCode().value());
            if (status != null && status.isError()) {
                var allowed = error.getHeaders().getAllow();
                if (!allowed.isEmpty()) {
                    exchange.getResponse().getHeaders().setAllow(allowed);
                }
                return write(exchange, status);
            }
        }
        return write(exchange, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public Mono<Void> write(ServerWebExchange exchange, HttpStatus status) {
        var response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.getHeaders().setCacheControl("no-store");
        var dto = new ErrorDto(status.value(), status.name(), status.getReasonPhrase(),
                RequestLogFilter.requestId(exchange));
        return response.writeWith(Mono.fromSupplier(() ->
                response.bufferFactory().wrap(mapper.writeValueAsBytes(dto))));
    }
}
