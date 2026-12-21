package com.managementcustomerservice.shared.infrastructure.adapter.in.rest;

import com.managementcustomerservice.generated.model.ProblemDto;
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
 * Writes problems raised by filters, before a controller can handle them.
 */
@Component
@RequiredArgsConstructor
public class ProblemWriter {
    private static final String BEARER = "Bearer";
    private final ProblemFactory problems;
    private final JsonMapper json;

    public void write(HttpServletRequest request, HttpServletResponse response, ErrorCode error) throws IOException {
        if (error == CommonError.UNAUTHORIZED) response.setHeader(HttpHeaders.WWW_AUTHENTICATE, BEARER);
        write(response, problems.create(request, error));
    }

    void write(HttpServletRequest request, HttpServletResponse response, TransportError error) throws IOException {
        write(response, problems.create(request, error));
    }

    private void write(HttpServletResponse response, ProblemDto problem) throws IOException {
        response.setStatus(problem.getStatus());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        json.writeValue(response.getOutputStream(), problem);
    }
}
