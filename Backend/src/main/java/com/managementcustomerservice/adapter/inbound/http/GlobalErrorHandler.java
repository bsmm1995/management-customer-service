package com.managementcustomerservice.adapter.inbound.http;

import com.managementcustomerservice.shared.domain.Problem;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import static com.managementcustomerservice.adapter.inbound.http.Responses.Detail;
import static com.managementcustomerservice.adapter.inbound.http.Responses.Failure;
import static com.managementcustomerservice.adapter.inbound.http.Responses.Fault;
import static com.managementcustomerservice.adapter.inbound.http.Responses.meta;

@RestControllerAdvice
public class GlobalErrorHandler {
    private final JsonMapper mapper;

    public GlobalErrorHandler(JsonMapper mapper) {
        this.mapper = mapper;
    }

    private Failure failure(String code, List<Detail> details) {
        String message = code.replace('_', ' ').toLowerCase(Locale.ROOT);
        return new Failure(meta(null), new Fault(code, Character.toUpperCase(message.charAt(0))
            + message.substring(1) + ".", details));
    }

    public void reject(HttpServletResponse response, int status) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        if (status == 401) response.setHeader("WWW-Authenticate", "Bearer");
        mapper.writeValue(response.getOutputStream(), failure(status == 401 ? "UNAUTHORIZED" : "ACCESS_DENIED", List.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Failure> invalid(MethodArgumentNotValidException ex) {
        var details = ex.getFieldErrors().stream().limit(100)
            .map(e -> new Detail(e.getField(), "INVALID_FIELD", "Check the field format and length.")).toList();
        return ResponseEntity.badRequest().body(failure("VALIDATION_FAILED", details));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Failure> handle(Exception ex) {
        var problem = classify(ex);
        return ResponseEntity.status(problem.status()).body(failure(problem.code(), List.of()));
    }

    private Problem classify(Exception ex) {
        if (ex instanceof Problem problem) return problem;
        if (ex instanceof DataIntegrityViolationException) return new Problem(409, "CONFLICT");
        if (ex instanceof ConstraintViolationException || ex instanceof IllegalArgumentException)
            return new Problem(400, "VALIDATION_FAILED");
        if (ex instanceof ErrorResponse error && error.getStatusCode().is4xxClientError()) {
            int status = error.getStatusCode().value();
            return new Problem(status, status == 404 ? "RESOURCE_NOT_FOUND" : "VALIDATION_FAILED");
        }
        LoggerFactory.getLogger(getClass()).error("requestId={} failure={}", MDC.get("requestId"), ex.getClass().getName());
        return new Problem(500, "INTERNAL_SERVER_ERROR");
    }
}
