package com.managementcustomerservice.shared.infrastructure.adapter.in.rest;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.slf4j.MDC;

import java.util.UUID;

/**
 * Request identifier shared by the response header, the response metadata and every log line.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class RequestTrace {
    static final String HEADER = "X-Request-Id";
    static final String KEY = "requestId";

    static UUID currentId() {
        String id = MDC.get(KEY);
        return id == null ? UUID.randomUUID() : UUID.fromString(id);
    }
}
