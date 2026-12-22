package com.managementcustomerservice.shared.infrastructure.adapter.in.rest.error;

import com.managementcustomerservice.generated.model.FieldViolationDto;
import com.managementcustomerservice.generated.model.ProblemResponseDto;
import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.domain.exception.ErrorCode;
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

import java.sql.SQLException;
import java.util.Set;
import java.util.stream.Stream;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
class GlobalExceptionHandler {
    private static final int MAX_VIOLATIONS = 100;
    private static final String UNIQUE_VIOLATION = "23505";
    private static final String FOREIGN_KEY_VIOLATION = "23503";
    private static final Set<String> CONFLICT_STATES = Set.of(UNIQUE_VIOLATION, FOREIGN_KEY_VIOLATION);
    private static final String INVALID_DATA_CLASS = "22";
    private static final String INVALID_FIELD = "Check the field format and length.";
    private final ProblemFactory problems;

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ProblemResponseDto> business(BusinessException exception, HttpServletRequest request) {
        return respond(request, exception.error());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemResponseDto> invalidBody(MethodArgumentNotValidException exception, HttpServletRequest request) {
        return violations(request, exception.getFieldErrors().stream().map(FieldError::getField));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ProblemResponseDto> invalidParameter(ConstraintViolationException exception, HttpServletRequest request) {
        return violations(request, exception.getConstraintViolations().stream()
            .map(violation -> lastNode(violation.getPropertyPath())));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ResponseEntity<ProblemResponseDto> invalidArgument(HandlerMethodValidationException exception, HttpServletRequest request) {
        return violations(request, exception.getParameterValidationResults().stream()
            .map(result -> result.getMethodParameter().getParameterName()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, TypeMismatchException.class})
    ResponseEntity<ProblemResponseDto> unreadable(HttpServletRequest request) {
        return respond(request, CommonError.VALIDATION_FAILED);
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    ResponseEntity<ProblemResponseDto> concurrentChange(HttpServletRequest request) {
        return respond(request, CommonError.CONFLICT);
    }

    /**
     * Only duplicates and broken references are conflicts. Any other violation is a defect that must reach the log.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ProblemResponseDto> integrity(DataIntegrityViolationException exception, HttpServletRequest request) {
        String state = exception.getMostSpecificCause() instanceof SQLException cause && cause.getSQLState() != null
            ? cause.getSQLState() : "";
        if (CONFLICT_STATES.contains(state)) {
            return respond(request, CommonError.CONFLICT);
        }
        if (state.startsWith(INVALID_DATA_CLASS)) {
            return respond(request, CommonError.VALIDATION_FAILED);
        }
        return unexpected(exception, request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ProblemResponseDto> unknownRoute(HttpServletRequest request) {
        return respond(request, CommonError.RESOURCE_NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemResponseDto> unexpected(Exception exception, HttpServletRequest request) {
        if (exception instanceof ErrorResponse response && response.getStatusCode().is4xxClientError()) {
            return respond(problems.create(request.getRequestURI(), response.getStatusCode()));
        }
        log.error("Unhandled failure", exception);
        return respond(problems.create(request.getRequestURI(), TransportError.INTERNAL_SERVER_ERROR));
    }

    private ResponseEntity<ProblemResponseDto> violations(HttpServletRequest request, Stream<String> fields) {
        var body = problems.create(request.getRequestURI(), CommonError.VALIDATION_FAILED);
        body.getError().setErrors(fields.distinct().sorted().limit(MAX_VIOLATIONS)
            .map(field -> new FieldViolationDto(field, INVALID_FIELD)).toList());
        return respond(body);
    }

    private static String lastNode(Path path) {
        String text = path.toString();
        return text.substring(text.lastIndexOf('.') + 1);
    }

    private ResponseEntity<ProblemResponseDto> respond(HttpServletRequest request, ErrorCode error) {
        return respond(problems.create(request.getRequestURI(), error));
    }

    private static ResponseEntity<ProblemResponseDto> respond(ProblemResponseDto body) {
        return ResponseEntity.status(body.getError().getStatus()).contentType(MediaType.APPLICATION_JSON).body(body);
    }
}
