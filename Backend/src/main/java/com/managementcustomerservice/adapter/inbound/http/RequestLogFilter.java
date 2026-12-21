package com.managementcustomerservice.adapter.inbound.http;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
final class RequestLogFilter implements WebFilter {
    private static final Logger LOG = LoggerFactory.getLogger(RequestLogFilter.class);
    private static final String REQUEST_ID = "X-Request-Id";

    static String requestId(ServerWebExchange exchange) {
        return (String) exchange.getAttributes().computeIfAbsent(REQUEST_ID, key -> UUID.randomUUID().toString());
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        long start = System.nanoTime();
        var response = exchange.getResponse();
        String id = requestId(exchange);
        response.getHeaders().set(REQUEST_ID, id);
        response.beforeCommit(() -> Mono.fromRunnable(() -> {
            var status = response.getStatusCode();
            int code = status == null ? 200 : status.value();
            var event = code >= 500 ? LOG.atError() : LOG.atInfo();
            event.log("requestId={} status={} durationMs={}", id, code,
                    TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
        }));
        return chain.filter(exchange);
    }
}
