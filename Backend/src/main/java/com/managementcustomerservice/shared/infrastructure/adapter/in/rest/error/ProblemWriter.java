package com.managementcustomerservice.shared.infrastructure.adapter.in.rest.error;

import com.managementcustomerservice.generated.model.ProblemResponseDto;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.domain.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

/**
 * Writes failures raised by filters, before a controller can handle them.
 */
@Component
@RequiredArgsConstructor
public class ProblemWriter {
    private static final String BEARER = "Bearer";
    private final ProblemFactory problems;
    private final JsonMapper json;

    public void write(HttpServletRequest request, HttpServletResponse response, ErrorCode error) throws IOException {
        if (error == CommonError.UNAUTHORIZED) response.setHeader(HttpHeaders.WWW_AUTHENTICATE, BEARER);
        write(response, problems.create(request.getRequestURI(), error));
    }

    public void write(HttpServletRequest request, HttpServletResponse response, TransportError error) throws IOException {
        write(response, problems.create(request.getRequestURI(), error));
    }

    private void write(HttpServletResponse response, ProblemResponseDto body) throws IOException {
        response.setStatus(body.getError().getStatus());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        json.writeValue(response.getOutputStream(), body);
    }
}
