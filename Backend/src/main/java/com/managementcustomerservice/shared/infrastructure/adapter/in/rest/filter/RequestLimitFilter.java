package com.managementcustomerservice.shared.infrastructure.adapter.in.rest.filter;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.error.ProblemWriter;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.error.TransportError;
import com.managementcustomerservice.shared.infrastructure.config.PublicEndpoints;
import com.managementcustomerservice.shared.infrastructure.config.RequestLimitProperties;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

/**
 * Slows down credential guessing and bulk registration, and rejects bodies no operation needs.
 */
@Component
@Order(RequestTraceFilter.ORDER + 1)
class RequestLimitFilter extends OncePerRequestFilter {
    private static final int MAX_TRACKED_CLIENTS = 50_000;
    private final RequestLimitProperties limits;
    private final ProblemWriter problems;
    private final Cache<String, Bucket> buckets;

    RequestLimitFilter(RequestLimitProperties limits, ProblemWriter problems) {
        this.limits = limits;
        this.problems = problems;
        this.buckets = Caffeine.newBuilder().maximumSize(MAX_TRACKED_CLIENTS)
            .expireAfterAccess(limits.period().multipliedBy(2)).build();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws IOException, ServletException {
        if (request.getContentLengthLong() > limits.maxBodySize().toBytes() || hasUnknownLength(request)) {
            problems.write(request, response, TransportError.PAYLOAD_TOO_LARGE);
            return;
        }
        if (PublicEndpoints.OPERATIONS.contains(request.getRequestURI())) {
            var usage = buckets.get(request.getRequestURI() + '|' + request.getRemoteAddr(), _ -> newBucket())
                .tryConsumeAndReturnRemaining(1);
            if (!usage.isConsumed()) {
                long seconds = Duration.ofNanos(usage.getNanosToWaitForRefill()).toSeconds() + 1;
                response.setHeader(HttpHeaders.RETRY_AFTER, Long.toString(seconds));
                problems.write(request, response, TransportError.TOO_MANY_REQUESTS);
                return;
            }
        }
        chain.doFilter(request, response);
    }

    /**
     * A chunked body has no declared length, so it could bypass the size limit.
     */
    private static boolean hasUnknownLength(HttpServletRequest request) {
        return request.getHeader(HttpHeaders.TRANSFER_ENCODING) != null;
    }

    private Bucket newBucket() {
        return Bucket.builder().addLimit(limit -> limit.capacity(limits.attempts())
            .refillGreedy(limits.attempts(), limits.period())).build();
    }
}
