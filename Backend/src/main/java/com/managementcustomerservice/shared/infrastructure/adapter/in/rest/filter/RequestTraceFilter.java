package com.managementcustomerservice.shared.infrastructure.adapter.in.rest.filter;

import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.trace.RequestTrace;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;

@Slf4j
@Component
@Order(RequestTraceFilter.ORDER)
class RequestTraceFilter extends OncePerRequestFilter {
    /**
     * Runs after the observation filter of Spring Boot, so these log lines also carry the trace identifier.
     */
    static final int ORDER = Ordered.HIGHEST_PRECEDENCE + 2;
    private static final long NANOS_PER_MILLI = 1_000_000;
    private static final String UNKNOWN_ROUTE = "-";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws IOException, ServletException {
        long start = System.nanoTime();
        response.setHeader(RequestTrace.HEADER, RequestTrace.start(request));
        try {
            chain.doFilter(request, response);
        } finally {
            log.info("method={} route={} status={} errorCode={} durationMs={}", request.getMethod(), route(request),
                response.getStatus(), RequestTrace.currentError(), (System.nanoTime() - start) / NANOS_PER_MILLI);
            RequestTrace.finish();
        }
    }

    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }

    /**
     * Logs the route template, because the real path is chosen by the client and may carry personal data.
     */
    private static Object route(HttpServletRequest request) {
        Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        return pattern == null ? UNKNOWN_ROUTE : pattern;
    }
}
