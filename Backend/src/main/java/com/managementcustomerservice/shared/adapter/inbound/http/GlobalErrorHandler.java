package com.managementcustomerservice.shared.adapter.inbound.http;

import com.managementcustomerservice.shared.adapter.inbound.http.Responses.Detail;
import com.managementcustomerservice.shared.adapter.inbound.http.Responses.Failure;
import com.managementcustomerservice.shared.adapter.inbound.http.Responses.Fault;
import com.managementcustomerservice.shared.domain.CommonError;
import com.managementcustomerservice.shared.domain.ErrorCode;
import com.managementcustomerservice.shared.domain.Problem;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalErrorHandler {
    private static final int MAX_DETAILS = 100;
    private static final String BEARER = "Bearer";
    private final JsonMapper mapper;

    public void reject(HttpServletResponse response, ErrorCode error) throws IOException {
        response.setStatus(error.status());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        if (error == CommonError.UNAUTHORIZED) response.setHeader(HttpHeaders.WWW_AUTHENTICATE, BEARER);
        mapper.writeValue(response.getOutputStream(), failure(error, List.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Failure> invalid(MethodArgumentNotValidException ex) {
        var field = CommonError.INVALID_FIELD;
        var details = ex.getFieldErrors().stream().limit(MAX_DETAILS)
            .map(e -> new Detail(e.getField(), field.name(), field.message())).toList();
        return respond(CommonError.VALIDATION_FAILED, details);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Failure> handle(Exception ex) {
        return respond(classify(ex), List.of());
    }

    private static ResponseEntity<Failure> respond(ErrorCode error, List<Detail> details) {
        return ResponseEntity.status(error.status()).body(failure(error, details));
    }

    private static Failure failure(ErrorCode error, List<Detail> details) {
        return new Failure(Responses.meta(null), new Fault(error.name(), error.message(), details));
    }

    private ErrorCode classify(Exception ex) {
        return switch (ex) {
            case Problem problem -> problem.error();
            case DataIntegrityViolationException _, ConcurrencyFailureException _ -> CommonError.CONFLICT;
            case ConstraintViolationException _, IllegalArgumentException _, TypeMismatchException _,
                 HttpMessageNotReadableException _ -> CommonError.VALIDATION_FAILED;
            case ErrorResponse response when response.getStatusCode().is4xxClientError() ->
                clientError(response.getStatusCode().value());
            default -> {
                log.error("requestId={} failure={}", MDC.get(RequestLogFilter.REQUEST_ID), ex.getClass().getName());
                yield CommonError.INTERNAL_SERVER_ERROR;
            }
        };
    }

    private static ErrorCode clientError(int status) {
        return Stream.of(CommonError.values()).filter(error -> error.status() == status).findFirst()
            .orElse(CommonError.VALIDATION_FAILED);
    }
}
