package com.managementcustomerservice.shared.infrastructure.adapter.in.rest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class RequestTraceFilter extends OncePerRequestFilter {
    private static final long NANOS_PER_MILLI = 1_000_000;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws IOException, ServletException {
        long start = System.nanoTime();
        String id = UUID.randomUUID().toString();
        MDC.put(RequestTrace.KEY, id);
        response.setHeader(RequestTrace.HEADER, id);
        try {
            chain.doFilter(request, response);
        } finally {
            // The path is left out because it is chosen by the client and may carry personal data.
            log.info("method={} status={} durationMs={}", request.getMethod(), response.getStatus(),
                (System.nanoTime() - start) / NANOS_PER_MILLI);
            MDC.remove(RequestTrace.KEY);
        }
    }
}
