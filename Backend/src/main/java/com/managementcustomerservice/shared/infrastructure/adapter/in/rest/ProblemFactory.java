package com.managementcustomerservice.shared.infrastructure.adapter.in.rest;

import com.managementcustomerservice.generated.model.ProblemDto;
import com.managementcustomerservice.shared.domain.exception.ErrorCode;
import com.managementcustomerservice.shared.domain.exception.ErrorKind;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.Clock;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class ProblemFactory {
    private static final String TYPE_PREFIX = "urn:problem:customer-service:";
    private final Clock clock;

    public ProblemDto create(HttpServletRequest request, ErrorCode error) {
        return create(request, statusOf(error.kind()), error.name(), error.message());
    }

    public ProblemDto create(HttpServletRequest request, TransportError error) {
        return create(request, error.status(), error.name(), error.message());
    }

    private ProblemDto create(HttpServletRequest request, HttpStatus status, String code, String detail) {
        var type = URI.create(TYPE_PREFIX + code.toLowerCase(Locale.ROOT).replace('_', '-'));
        return new ProblemDto(type, status.getReasonPhrase(), status.value(), detail,
            request.getRequestURI(), code, RequestTrace.currentId(), clock.instant());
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
