package com.managementcustomerservice.shared.infrastructure.adapter.in.rest;

import com.managementcustomerservice.generated.model.FieldViolationDto;
import com.managementcustomerservice.generated.model.ProblemDto;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Stream;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
class GlobalExceptionHandler {
    private static final int MAX_VIOLATIONS = 100;
    private static final String INVALID_FIELD = "Check the field format and length.";
    private final ProblemFactory problems;

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ProblemDto> business(BusinessException exception, HttpServletRequest request) {
        return respond(problems.create(request, exception.error()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDto> invalidBody(MethodArgumentNotValidException exception, HttpServletRequest request) {
        return violations(request, exception.getFieldErrors().stream().map(FieldError::getField));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ProblemDto> invalidParameter(ConstraintViolationException exception, HttpServletRequest request) {
        return violations(request, exception.getConstraintViolations().stream()
            .map(violation -> lastNode(violation.getPropertyPath())));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ResponseEntity<ProblemDto> invalidArgument(HandlerMethodValidationException exception, HttpServletRequest request) {
        return violations(request, exception.getParameterValidationResults().stream()
            .map(result -> result.getMethodParameter().getParameterName()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, TypeMismatchException.class})
    ResponseEntity<ProblemDto> unreadable(HttpServletRequest request) {
        return respond(problems.create(request, CommonError.VALIDATION_FAILED));
    }

    @ExceptionHandler({DataIntegrityViolationException.class, ConcurrencyFailureException.class})
    ResponseEntity<ProblemDto> conflict(HttpServletRequest request) {
        return respond(problems.create(request, CommonError.CONFLICT));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ProblemDto> unknownRoute(HttpServletRequest request) {
        return respond(problems.create(request, CommonError.RESOURCE_NOT_FOUND));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDto> unexpected(Exception exception, HttpServletRequest request) {
        if (exception instanceof ErrorResponse response && response.getStatusCode().is4xxClientError()) {
            return respond(TransportError.of(response.getStatusCode()).map(error -> problems.create(request, error))
                .orElseGet(() -> problems.create(request, CommonError.VALIDATION_FAILED)));
        }
        log.error("Unhandled failure of type {}", exception.getClass().getName());
        return respond(problems.create(request, TransportError.INTERNAL_SERVER_ERROR));
    }

    private ResponseEntity<ProblemDto> violations(HttpServletRequest request, Stream<String> fields) {
        var problem = problems.create(request, CommonError.VALIDATION_FAILED);
        problem.setErrors(fields.distinct().sorted().limit(MAX_VIOLATIONS)
            .map(field -> new FieldViolationDto(field, INVALID_FIELD)).toList());
        return respond(problem);
    }

    private static String lastNode(Path path) {
        String text = path.toString();
        return text.substring(text.lastIndexOf('.') + 1);
    }

    private static ResponseEntity<ProblemDto> respond(ProblemDto problem) {
        return ResponseEntity.status(problem.getStatus()).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem);
    }
}
