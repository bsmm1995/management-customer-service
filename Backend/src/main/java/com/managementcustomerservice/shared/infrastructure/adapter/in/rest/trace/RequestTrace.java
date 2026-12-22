package com.managementcustomerservice.shared.infrastructure.adapter.in.rest.trace;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.slf4j.MDC;

import java.util.UUID;

/**
 * Request identifier shared by the response header, the response metadata and every log line.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RequestTrace {
    public static final String HEADER = "X-Request-Id";
    private static final String ID_KEY = "requestId";
    private static final String ERROR_KEY = "errorCode";
    private static final String NO_ERROR = "-";

    /**
     * The container handles some failures in a second dispatch, which must keep the identifier of the first one.
     */
    public static String start(HttpServletRequest request) {
        if (!(request.getAttribute(HEADER) instanceof String)) {
            request.setAttribute(HEADER, UUID.randomUUID().toString());
        }
        String id = (String) request.getAttribute(HEADER);
        MDC.put(ID_KEY, id);
        return id;
    }

    public static void finish() {
        MDC.remove(ID_KEY);
        MDC.remove(ERROR_KEY);
    }

    public static UUID currentId() {
        String id = MDC.get(ID_KEY);
        return id == null ? UUID.randomUUID() : UUID.fromString(id);
    }

    public static void recordError(String code) {
        MDC.put(ERROR_KEY, code);
    }

    public static String currentError() {
        String code = MDC.get(ERROR_KEY);
        return code == null ? NO_ERROR : code;
    }
}
