package com.managementcustomerservice.shared.infrastructure.adapter.in.rest.error;

import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.trace.RequestTrace;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.Request;
import org.apache.catalina.connector.Response;
import org.apache.catalina.valves.ErrorReportValve;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Replaces the HTML page that Tomcat sends for requests it rejects before any filter runs.
 */
@Slf4j
@RequiredArgsConstructor
class MalformedRequestValve extends ErrorReportValve {
    private static final int FIRST_ERROR_STATUS = 400;
    private static final String UNKNOWN_PATH = "/";
    private final ProblemFactory problems;
    private final JsonMapper json;

    @Override
    protected void report(Request request, Response response, Throwable failure) {
        int status = response.getStatus();
        if (status < FIRST_ERROR_STATUS || response.getContentWritten() > 0 || !response.setErrorReported()) return;
        response.setHeader(RequestTrace.HEADER, RequestTrace.start(request));
        try {
            String path = request.getRequestURI();
            var body = problems.create(path == null ? UNKNOWN_PATH : path, HttpStatusCode.valueOf(status));
            response.setStatus(body.getError().getStatus());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8);
            var writer = response.getReporter();
            if (writer != null) {
                writer.write(json.writeValueAsString(body));
                response.finishResponse();
            }
            log.warn("The server rejected a malformed request. status={}", status);
        } catch (IOException _) {
            log.debug("The client closed the connection before the error was written.");
        } finally {
            RequestTrace.finish();
        }
    }
}
