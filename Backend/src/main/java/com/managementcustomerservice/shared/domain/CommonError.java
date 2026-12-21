package com.managementcustomerservice.shared.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum CommonError implements ErrorCode {
    VALIDATION_FAILED(400, "Validation failed."),
    INVALID_FIELD(400, "Check the field format and length."),
    INVALID_RANGE(400, "The start date must not be after the end date."),
    UNAUTHORIZED(401, "Authentication is required."),
    ACCESS_DENIED(403, "Access denied."),
    RESOURCE_NOT_FOUND(404, "Resource not found."),
    METHOD_NOT_ALLOWED(405, "Method not allowed."),
    NOT_ACCEPTABLE(406, "Requested format is not available."),
    CONFLICT(409, "The resource already exists or changed state."),
    UNSUPPORTED_MEDIA_TYPE(415, "Unsupported media type."),
    INTERNAL_SERVER_ERROR(500, "Internal server error.");

    private final int status;
    private final String message;
}
