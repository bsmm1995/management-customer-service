package com.managementcustomerservice.shared.infrastructure.adapter.in.rest.error;

import com.managementcustomerservice.generated.model.ProblemDto;
import com.managementcustomerservice.generated.model.ProblemResponseDto;
import com.managementcustomerservice.shared.domain.exception.CommonError;
import com.managementcustomerservice.shared.domain.exception.ErrorCode;
import com.managementcustomerservice.shared.domain.exception.ErrorKind;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.trace.RequestTrace;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Arrays;
import java.util.Locale;

/**
 * Builds the envelope shared by every failed response.
 */
@Component
@RequiredArgsConstructor
class ProblemFactory {
    private static final String TYPE_PREFIX = "urn:problem:customer-service:";
    private final ApiResponses responses;

    ProblemResponseDto create(String path, ErrorCode error) {
        return create(path, statusOf(error.kind()), error.name(), error.message());
    }

    ProblemResponseDto create(String path, TransportError error) {
        return create(path, error.status(), error.name(), error.message());
    }

    /**
     * Describes a failure that the framework or the container reports only as a status.
     */
    ProblemResponseDto create(String path, HttpStatusCode status) {
        return TransportError.of(status).map(error -> create(path, error))
            .orElseGet(() -> create(path, commonErrorOf(status)));
    }

    private ProblemResponseDto create(String path, HttpStatus status, String code, String detail) {
        RequestTrace.recordError(code);
        var type = URI.create(TYPE_PREFIX + code.toLowerCase(Locale.ROOT).replace('_', '-'));
        var problem = new ProblemDto(type, status.getReasonPhrase(), status.value(), detail, path, code);
        return new ProblemResponseDto(responses.metadata(), problem);
    }

    private static CommonError commonErrorOf(HttpStatusCode status) {
        return Arrays.stream(new CommonError[]{CommonError.UNAUTHORIZED, CommonError.ACCESS_DENIED,
                CommonError.RESOURCE_NOT_FOUND, CommonError.CONFLICT})
            .filter(error -> statusOf(error.kind()).isSameCodeAs(status)).findFirst()
            .orElse(CommonError.VALIDATION_FAILED);
    }

    private static HttpStatus statusOf(ErrorKind kind) {
        return switch (kind) {
            case INVALID -> HttpStatus.BAD_REQUEST;
            case UNAUTHENTICATED -> HttpStatus.UNAUTHORIZED;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case UNPROCESSABLE -> HttpStatus.UNPROCESSABLE_CONTENT;
        };
    }
}
