package com.managementcustomerservice.shared.infrastructure.adapter.in.rest.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

import java.util.Arrays;
import java.util.Optional;

/**
 * Failures that only exist in HTTP and therefore stay outside the domain catalogs.
 */
@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum TransportError {
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed."),
    NOT_ACCEPTABLE(HttpStatus.NOT_ACCEPTABLE, "Requested format is not available."),
    PAYLOAD_TOO_LARGE(HttpStatus.CONTENT_TOO_LARGE, "The request body is too large."),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported media type."),
    TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "Too many requests. Try again later."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error."),
    SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "The service is not available. Try again later.");

    private final HttpStatus status;
    private final String message;

    static Optional<TransportError> of(HttpStatusCode status) {
        return Arrays.stream(values()).filter(error -> error.status.isSameCodeAs(status)).findFirst();
    }
}
